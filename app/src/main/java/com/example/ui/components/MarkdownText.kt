package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PurplePrimary

@Composable
fun ChatMarkdownText(
    markdown: String,
    textColor: Color = InkPrimary,
    modifier: Modifier = Modifier,
) {
    val lines = remember(markdown) {
        markdown.replace("\r\n", "\n").lines()
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        lines.forEach { rawLine ->
            val line = rawLine.trimEnd()
            when {
                line.isBlank() -> Unit

                line.startsWith("### ") -> Text(
                    text = parseInlineBold(line.removePrefix("### ").trim(), textColor),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )

                line.startsWith("## ") -> Text(
                    text = parseInlineBold(line.removePrefix("## ").trim(), textColor),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )

                line.startsWith("# ") -> Text(
                    text = parseInlineBold(line.removePrefix("# ").trim(), textColor),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PurplePrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )

                line.trimStart().startsWith("- ") || line.trimStart().startsWith("* ") || line.trimStart().startsWith("• ") -> {
                    val content = line.trimStart().drop(2).trim()
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PurplePrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 6.dp),
                        )
                        Text(
                            text = parseInlineBold(content, textColor),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                else -> Text(
                    text = parseInlineBold(line, textColor),
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                )
            }
        }
    }
}

private fun parseInlineBold(text: String, baseColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var idx = 0
        while (idx < text.length) {
            val startBold = text.indexOf("**", idx)
            if (startBold == -1) {
                append(text.substring(idx))
                break
            }
            if (startBold > idx) {
                append(text.substring(idx, startBold))
            }
            val endBold = text.indexOf("**", startBold + 2)
            if (endBold == -1) {
                append(text.substring(startBold))
                break
            }
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = baseColor,
                )
            ) {
                append(text.substring(startBold + 2, endBold))
            }
            idx = endBold + 2
        }
    }
}
