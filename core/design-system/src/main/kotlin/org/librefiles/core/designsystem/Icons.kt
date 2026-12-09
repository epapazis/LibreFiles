package org.librefiles.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource

/** The original LibreFiles icon set (24dp outline vectors, drawn for this project). */
enum class LibreGlyph(@DrawableRes val resId: Int) {
    Back(R.drawable.lf_ic_back),
    Settings(R.drawable.lf_ic_settings),
    InternalStorage(R.drawable.lf_ic_internal_storage),
    RemovableStorage(R.drawable.lf_ic_removable_storage),
}

/** Pass `contentDescription = null` only for icons that are purely decorative. */
@Composable
fun LibreIcon(
    glyph: LibreGlyph,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = painterResource(glyph.resId),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}
