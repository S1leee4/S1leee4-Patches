package app.noam.patches.chesscom.board

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.markFeaturePatched
import com.android.tools.smali.dexlib2.iface.Method

private const val BLINDFOLD = "${Constants.EXTENSION_PACKAGE}/board/Blindfold;"
private const val ANIMATED_PIECE = "Lcom/chess/chessboard/view/viewlayers/AnimatedPiece;"
private const val PIECE_VIEW = "Lcom/chess/chessboard/view/viewlayers/PieceView;"
private const val V2_PIECES_VIEW = "Lcom/chess/chessboard/v2/PiecesView;"

@Suppress("unused")
val blindfoldPatch = bytecodePatch(
    name = "Blindfold mode",
    description = "Adds a Blindfold mode toggle in S1leee4's Patches that hides all pieces on the board while keeping squares, coordinates and moves active.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("blindfoldPatched")

        val targets = mutableSetOf<String>()
        targets += ANIMATED_PIECE

        mutableClassDefByOrNull(PIECE_VIEW)?.fields?.forEach { field ->
            val candidate = mutableClassDefByOrNull(field.type) ?: return@forEach
            if (candidate.methods.any { it.isOnDraw() }) {
                targets += candidate.type
            }
        }

        mutableClassDefByOrNull(V2_PIECES_VIEW)?.fields?.forEach { field ->
            if (!field.type.startsWith("[L")) return@forEach
            val elemType = field.type.substring(1)
            val candidate = mutableClassDefByOrNull(elemType) ?: return@forEach
            if (candidate.methods.any { it.isOnDraw() }) {
                targets += candidate.type
            }
        }

        for (type in targets) {
            val clazz = mutableClassDefByOrNull(type) ?: continue
            val onDraw = clazz.methods.firstOrNull { it.isOnDraw() } ?: continue
            onDraw.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $BLINDFOLD->enabled()Z
                    move-result v0
                    if-eqz v0, :draw
                    return-void
                """,
                ExternalLabel("draw", onDraw.getInstruction(0)),
            )
        }
    }
}

private fun Method.isOnDraw(): Boolean =
    name == "onDraw" &&
        returnType == "V" &&
        parameterTypes.size == 1 &&
        parameterTypes[0].toString() == "Landroid/graphics/Canvas;"
