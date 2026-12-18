package editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private val GCodeTokenRegex =
    Regex(
        """(\([^)]*\)|;.*$)|(\b[Gg]\d+(?:\.\d+)?)|(\b[Mm]\d+)|(\b[Oo]<[^>]+>|#<[^>]+>|#\d+)|(\b[XxZzYyIiJjKkRr]\s*[-+]?\d*\.?\d+)|(\b[FfSsTtPpQqLl]\s*[-+]?\d*\.?\d+)""",
        RegexOption.MULTILINE,
    )

data class GCodeHighlightColors(
    val comment: Color = Color(0xFF6A9955),
    val gCode: Color = Color(0xFF4FC1FF),
    val mCode: Color = Color(0xFFC586C0),
    val variable: Color = Color(0xFFCE9178),
    val axis: Color = Color(0xFF9CDCFE),
    val param: Color = Color(0xFFDCDCAA),
)

fun highlightGCode(
    raw: String,
    colors: GCodeHighlightColors = GCodeHighlightColors(),
): AnnotatedString = buildAnnotatedString {
    append(raw)
    for (match in GCodeTokenRegex.findAll(raw)) {
        val color = when {
            match.groups[1] != null -> colors.comment
            match.groups[2] != null -> colors.gCode
            match.groups[3] != null -> colors.mCode
            match.groups[4] != null -> colors.variable
            match.groups[5] != null -> colors.axis
            match.groups[6] != null -> colors.param
            else -> null
        }
        if (color != null) {
            val weight = if (match.groups[2] != null || match.groups[3] != null) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            }
            addStyle(
                SpanStyle(color = color, fontWeight = weight),
                match.range.first,
                match.range.last + 1,
            )
        }
    }
}

class GCodeVisualTransformation(
    private val colors: GCodeHighlightColors = GCodeHighlightColors(),
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(highlightGCode(text.text, colors), OffsetMapping.Identity)
}
