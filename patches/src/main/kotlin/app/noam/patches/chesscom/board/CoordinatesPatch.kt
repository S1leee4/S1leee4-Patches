package app.noam.patches.chesscom.board

import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.chesscom.arrows.arrowsPatch
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.markFeaturePatched

@Suppress("unused")
val coordinatesPatch = bytecodePatch(
    name = "All-square coordinates",
    description = "Adds an All-square coordinates toggle in S1leee4's Patches and the Quick Menu " +
        "that shows subtle a1–h8 notation on every square of the board.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsPatch)

    execute {
        markFeaturePatched("coordinatesPatched")
    }
}
