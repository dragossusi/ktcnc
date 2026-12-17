package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okio.Path.Companion.toOkioPath
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.direct
import org.kodein.di.instance
import ro.dragossusi.backend.database.KtcncDatabase
import ro.dragossusi.backend.database.di.databaseModule
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.MadeOf
import ro.dragossusi.data.lathetools.api.model.ToolHolder
import ro.dragossusi.data.lathetools.api.model.ToolHolderType
import ro.dragossusi.data.lathetools.api.model.ToolType
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial
import ro.dragossusi.data.lathetools.local.di.ToolsLocalModule
import ro.dragossusi.initializer.Initializer
import ro.dragossusi.model.SpindleDirection
import ro.dragossusi.model.TipOrientation

class ToolsServiceImplTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var db: KtcncDatabase
    private lateinit var dbInitializer: Initializer
    private lateinit var service: ToolsServiceImpl

    @Before
    fun setUp() {
        val dir = tempFolder.newFolder("ktcnc-test-db").toOkioPath()
        val di = DI {
            bindProvider(tag = "app_dir") { dir }
            importAll(
                databaseModule(),
                ToolsLocalModule,
            )
        }.direct

        db = di.instance()
        dbInitializer = di.instance("database")
        service = ToolsServiceImpl(
            latheToolRepository = di.instance(),
            toolHolderRepository = di.instance(),
            cuttingInsertsRepository = di.instance(),
            workpieceMaterialRepository = di.instance(),
            feedsAndSpeedsRepository = di.instance(),
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `database initializer seeds default tools and is idempotent`() = runTest {
        dbInitializer.initialise()
        val firstInserts = service.findAllCuttingInserts()
        val firstTools = service.getLatheTools()
        val firstHolders = service.getToolHolders()
        val firstMaterials = service.findAllWorkpieceMaterials()

        assertEquals(4, firstInserts.size)
        assertEquals(5, firstTools.size)
        assertEquals(5, firstHolders.size)
        assertEquals(6, firstMaterials.size)
        assertTrue(firstMaterials.any { it.name == "Hardened Steel" })

        // Re-running initializer must not duplicate rows
        dbInitializer.initialise()
        assertEquals(firstInserts.size, service.findAllCuttingInserts().size)
        assertEquals(firstTools.size, service.getLatheTools().size)
        assertEquals(firstHolders.size, service.getToolHolders().size)
        assertEquals(firstMaterials.size, service.findAllWorkpieceMaterials().size)
    }

    @Test
    fun `cutting insert CRUD preserves id on update and delete`() = runTest {
        service.insertCuttingInsert(
            CuttingInsert(
                madeOf = MadeOf.Carbide,
                code = "CNMG120408",
                tipRadius = 0.8,
                tipAngle = 80.0,
                size = 12.7,
            )
        )
        val inserted = service.findAllCuttingInserts().single()
        assertNotNull(inserted.id)
        assertEquals("CNMG120408", inserted.code)

        service.updateCuttingInsert(inserted.copy(tipRadius = 0.4, code = "CNMG120404"))
        val updated = service.findAllCuttingInserts().single()
        assertEquals(inserted.id, updated.id)
        assertEquals(0.4, updated.tipRadius, 1e-6)
        assertEquals("CNMG120404", updated.code)

        service.deleteCuttingInsert(updated)
        assertTrue(service.findAllCuttingInserts().isEmpty())
    }

    @Test
    fun `all lathe tool subtypes round-trip through Room and kotlinx serialization Json`() = runTest {
        service.insertCuttingInsert(
            CuttingInsert(
                madeOf = MadeOf.Carbide,
                code = "DNMG",
                tipRadius = 0.4,
                tipAngle = 55.0,
                size = 12.0,
            )
        )
        val insert = service.findAllCuttingInserts().single()

        val toolsToCreate = listOf(
            LatheTool.Turning(
                insert = insert,
                tipOrientation = TipOrientation.Position2,
                frontAngle = 5.0,
                backAngle = 7.0,
                spindleDirection = SpindleDirection.Reverse,
            ),
            LatheTool.Boring(
                insert = insert,
                tipOrientation = TipOrientation.Position3,
                frontAngle = 3.0,
                backAngle = 4.0,
                spindleDirection = SpindleDirection.Reverse,
                minBoreDiameter = 16.0,
                maxZDepth = 45.0,
            ),
            LatheTool.Drilling(toolDiameter = 10.0, maxZDepth = 60.0),
            LatheTool.Reaming(toolDiameter = 10.0, maxZDepth = 50.0),
            LatheTool.Parting(insert = insert, bladeWidth = 2.5, maxXDepth = 25.0),
            LatheTool.Grooving(
                insert = insert,
                tipOrientation = TipOrientation.Position6,
                spindleDirection = SpindleDirection.Reverse,
                bladeWidth = 3.0,
                maxXDepth = 12.0,
            ),
            LatheTool.OdThreading(insert = insert, minPitch = 0.5, maxPitch = 3.0),
            LatheTool.IdThreading(insert = insert, minPitch = 0.75, maxPitch = 2.5, maxZDepth = 30.0),
            LatheTool.Slotting(bladeWidth = 4.0, maxZDepth = 20.0),
        )

        toolsToCreate.forEach { service.createLatheTool(it) }
        val loaded = service.getLatheTools()
        assertEquals(toolsToCreate.size, loaded.size)

        val turning = loaded.filterIsInstance<LatheTool.Turning>().single()
        assertEquals(5.0, turning.frontAngle, 1e-6)
        assertEquals(7.0, turning.backAngle, 1e-6)

        val reaming = loaded.filterIsInstance<LatheTool.Reaming>().single()
        service.updateLatheTool(reaming.copy(toolDiameter = 12.0))
        val updatedReaming = service.getLatheTools().filterIsInstance<LatheTool.Reaming>().single()
        assertEquals(ToolType.Reaming, updatedReaming.type)
        assertEquals(12.0, updatedReaming.toolDiameter, 1e-6)

        val slotting = loaded.filterIsInstance<LatheTool.Slotting>().single()
        service.updateLatheTool(slotting.copy(bladeWidth = 5.0))
        val updatedSlotting = service.getLatheTools().filterIsInstance<LatheTool.Slotting>().single()
        assertEquals(ToolType.Slotting, updatedSlotting.type)
        assertEquals(5.0, updatedSlotting.bladeWidth, 1e-6)

        // Verify kotlinx.serialization Json round-trip (same serializer used by kRPC /tools)
        val encoded = Json.encodeToString(loaded)
        val decoded = Json.decodeFromString<List<LatheTool>>(encoded)
        assertEquals(loaded, decoded)

        // Delete one tool
        assertTrue(service.deleteLatheTool(updatedSlotting))
        assertFalse(service.getLatheTools().any { it.toolId == updatedSlotting.toolId })
    }

    @Test
    fun `tool holder mounting and unmounted tools query work end-to-end`() = runTest {
        service.createLatheTool(LatheTool.Drilling(toolDiameter = 8.0, maxZDepth = 50.0))
        val drill = service.getLatheTools().single()
        assertEquals(1, service.getUnmountedLatheTools().size)

        val holder = ToolHolder(
            holderNumber = 1,
            type = ToolHolderType.Generic,
            latheTool = drill,
            clampingPosition = 2,
            xOffset = 1.25,
            zOffset = -3.5,
        )
        service.createToolHolder(holder)

        val loadedHolders = service.getToolHolders()
        assertEquals(1, loadedHolders.size)
        assertEquals(drill.toolId, loadedHolders.single().latheTool?.toolId)
        assertEquals(2, loadedHolders.single().clampingPosition)
        assertTrue(service.getUnmountedLatheTools().isEmpty())

        // Verify ToolHolder JSON serialization round-trip
        val encoded = Json.encodeToString(loadedHolders)
        val decoded = Json.decodeFromString<List<ToolHolder>>(encoded)
        assertEquals(loadedHolders, decoded)

        // Unmount tool and verify it reappears in unmounted tools
        service.updateToolHolder(loadedHolders.single().copy(latheTool = null))
        assertEquals(1, service.getUnmountedLatheTools().size)

        assertTrue(service.deleteToolHolder(loadedHolders.single()))
        assertTrue(service.getToolHolders().isEmpty())
    }

    @Test
    fun `workpiece materials insert and query`() = runTest {
        service.insertWorkpieceMaterial(WorkpieceMaterial(name = "Aluminum 6061"))
        val materials = service.findAllWorkpieceMaterials()
        assertEquals(1, materials.size)
        assertEquals("Aluminum 6061", materials.single().name)
    }

    @Test
    fun `feeds and speeds CRUD and JSON serialization round-trip`() = runTest {
        service.insertCuttingInsert(
            CuttingInsert(
                madeOf = MadeOf.Carbide,
                code = "CCMT09T304",
                tipRadius = 0.4,
                tipAngle = 80.0,
                size = 9.5,
            )
        )
        service.insertWorkpieceMaterial(WorkpieceMaterial(name = "Steel 1018"))
        val insertId = service.findAllCuttingInserts().single().id!!
        val materialId = service.findAllWorkpieceMaterials().single().id!!

        service.upsertFeedsAndSpeeds(
            FeedsAndSpeedsEntry(
                insertId = insertId,
                materialId = materialId,
                cssMin = 120.0,
                cssMax = 220.0,
                feedMin = 0.08,
                feedMax = 0.25,
                docMin = 0.2,
                docMax = 2.5,
            )
        )

        val entries = service.findFeedsAndSpeedsByInsert(insertId)
        assertEquals(1, entries.size)
        val created = entries.single()
        assertNotNull(created.id)
        assertEquals(120.0, created.cssMin, 1e-6)

        // Update existing entry via upsert
        service.upsertFeedsAndSpeeds(created.copy(cssMax = 260.0))
        val updated = service.findAllFeedsAndSpeeds().single()
        assertEquals(created.id, updated.id)
        assertEquals(260.0, updated.cssMax, 1e-6)

        // Verify JSON serialization round-trip
        val encoded = Json.encodeToString(updated)
        val decoded = Json.decodeFromString<FeedsAndSpeedsEntry>(encoded)
        assertEquals(updated, decoded)

        service.deleteFeedsAndSpeeds(updated)
        assertTrue(service.findAllFeedsAndSpeeds().isEmpty())
    }
}
