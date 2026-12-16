"""Bazel rule and macro for generating Compose Multiplatform Resources."""

load("@rules_java//java:defs.bzl", "java_import")
load("@rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

def _compose_resources_gen_impl(ctx):
    kt_out = ctx.actions.declare_file(ctx.label.name + "_Res.kt")
    jar_out = ctx.actions.declare_file(ctx.label.name + "_resources.jar")

    args = ctx.actions.args()
    args.add(ctx.file._generator.path)
    args.add("--package", ctx.attr.package_name)
    args.add("--resource-root", ctx.attr.resource_root)
    args.add("--output-kt", kt_out.path)
    args.add("--output-jar", jar_out.path)
    args.add_all(ctx.files.srcs)

    ctx.actions.run_shell(
        inputs = ctx.files.srcs + [ctx.file._generator],
        outputs = [kt_out, jar_out],
        arguments = [args],
        command = 'python3 "$@"',
        mnemonic = "ComposeResourcesGen",
        progress_message = "Generating Compose resources for %s" % ctx.attr.package_name,
    )

    return [
        DefaultInfo(files = depset([kt_out, jar_out])),
        OutputGroupInfo(
            kt = depset([kt_out]),
            jar = depset([jar_out]),
        ),
    ]

_compose_resources_gen = rule(
    implementation = _compose_resources_gen_impl,
    attrs = {
        "srcs": attr.label_list(allow_files = True, mandatory = True),
        "package_name": attr.string(mandatory = True),
        "resource_root": attr.string(mandatory = True),
        "_generator": attr.label(
            default = Label("//third_party/kotlin/compose:generate_compose_resources.py"),
            allow_single_file = True,
        ),
    },
)

def compose_resources(name, package_name, srcs, resource_root = None, visibility = None):
    """Generates Compose Resources Kotlin accessors and runtime resource JAR."""
    if resource_root == None:
        resource_root = native.package_name() + "/composeResources"

    gen_name = name + "_gen"
    kt_name = name + "_kt"
    jar_name = name + "_jar"
    res_import_name = name + "_res_import"

    _compose_resources_gen(
        name = gen_name,
        srcs = srcs,
        package_name = package_name,
        resource_root = resource_root,
    )

    native.filegroup(
        name = kt_name,
        srcs = [":" + gen_name],
        output_group = "kt",
    )

    native.filegroup(
        name = jar_name,
        srcs = [":" + gen_name],
        output_group = "jar",
    )

    java_import(
        name = res_import_name,
        jars = [":" + jar_name],
    )

    kt_jvm_library(
        name = name,
        srcs = [":" + kt_name],
        visibility = visibility,
        exports = [
            ":" + res_import_name,
            "@maven//:org_jetbrains_compose_components_components_resources_desktop",
        ],
        deps = [
            "@maven//:org_jetbrains_compose_components_components_resources_desktop",
        ],
    )

def _compose_drawable_gen_impl(ctx):
    kt_out = ctx.actions.declare_file(ctx.attr.drawable_name + "_Drawable.kt")
    jar_out = ctx.actions.declare_file(ctx.attr.drawable_name + "_drawable.jar")

    args = ctx.actions.args()
    args.add(ctx.file._generator.path)
    args.add("--package", ctx.attr.package_name)
    args.add("--name", ctx.attr.drawable_name)
    args.add("--src", ctx.file.src.path)
    args.add("--output-kt", kt_out.path)
    args.add("--output-jar", jar_out.path)

    ctx.actions.run_shell(
        inputs = [ctx.file.src, ctx.file._generator],
        outputs = [kt_out, jar_out],
        arguments = [args],
        command = 'python3 "$@"',
        mnemonic = "ComposeDrawableGen",
        progress_message = "Generating Compose drawable %s" % ctx.attr.drawable_name,
    )

    return [
        DefaultInfo(files = depset([kt_out, jar_out])),
        OutputGroupInfo(
            kt = depset([kt_out]),
            jar = depset([jar_out]),
        ),
    ]

_compose_drawable_gen = rule(
    implementation = _compose_drawable_gen_impl,
    attrs = {
        "src": attr.label(allow_single_file = True, mandatory = True),
        "drawable_name": attr.string(mandatory = True),
        "package_name": attr.string(mandatory = True),
        "_generator": attr.label(
            default = Label("//third_party/kotlin/compose:generate_compose_drawable.py"),
            allow_single_file = True,
        ),
    },
)

def compose_drawable(
        name,
        src,
        drawable_name = None,
        package_name = "ro.dragossusi.resources",
        visibility = ["//visibility:public"]):
    """Generates a reusable Compose DrawableResource library target for a single icon."""
    if drawable_name == None:
        drawable_name = name

    gen_name = name + "_gen"
    kt_name = name + "_kt"
    jar_name = name + "_jar"
    res_import_name = name + "_res_import"

    _compose_drawable_gen(
        name = gen_name,
        src = src,
        drawable_name = drawable_name,
        package_name = package_name,
    )

    native.filegroup(
        name = kt_name,
        srcs = [":" + gen_name],
        output_group = "kt",
    )

    native.filegroup(
        name = jar_name,
        srcs = [":" + gen_name],
        output_group = "jar",
    )

    java_import(
        name = res_import_name,
        jars = [":" + jar_name],
    )

    kt_jvm_library(
        name = name,
        srcs = [":" + kt_name],
        visibility = visibility,
        exports = [
            "//resources:res",
            ":" + res_import_name,
            "@maven//:org_jetbrains_compose_components_components_resources_desktop",
        ],
        deps = [
            "//resources:res",
            "@maven//:org_jetbrains_compose_components_components_resources_desktop",
        ],
    )
