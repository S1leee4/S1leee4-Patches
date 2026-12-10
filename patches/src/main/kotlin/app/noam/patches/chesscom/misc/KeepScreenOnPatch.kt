package app.noam.patches.chesscom.misc

import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.markFeaturePatched

@Suppress("unused")
val keepScreenOnPatch = bytecodePatch(
    name = "Keep screen on",
    description = "Keeps the screen awake whenever Chess.com is open. Switch it in S1leee4's Patches.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("keepScreenOnPatched")
    }
}
