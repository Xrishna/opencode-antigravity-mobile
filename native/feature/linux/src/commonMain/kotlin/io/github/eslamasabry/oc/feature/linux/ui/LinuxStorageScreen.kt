package io.github.eslamasabry.oc.feature.linux.ui

import io.github.eslamasabry.oc.ui.kit.frame.kitPageScrollState
import io.github.eslamasabry.oc.ui.kit.frame.KitScreenEdges
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import io.github.eslamasabry.oc.feature.linux.manager.LinuxStorage
import io.github.eslamasabry.oc.feature.linux.manager.LinuxStorageCategory
import io.github.eslamasabry.oc.feature.linux.presentation.CleanupResult
import io.github.eslamasabry.oc.feature.linux.presentation.LinuxStorageActions
import io.github.eslamasabry.oc.feature.linux.presentation.LinuxStorageUi
import io.github.eslamasabry.oc.ui.design.color.StatusTone
import io.github.eslamasabry.oc.ui.design.type.TypeRole
import io.github.eslamasabry.oc.ui.kit.*
import io.github.eslamasabry.oc.ui.kit.KitText
import io.github.eslamasabry.oc.ui.kit.content.storage.KitStorageBreakdownPanel
import io.github.eslamasabry.oc.ui.kit.content.storage.KitStorageSliceUi
import io.github.eslamasabry.oc.ui.kit.foundation.KitLineAction
import io.github.eslamasabry.oc.ui.kit.frame.KitScreen
import io.github.eslamasabry.oc.ui.kit.frame.KitScreenWidth
import io.github.eslamasabry.oc.ui.kit.frame.KitTopBar
import io.github.eslamasabry.oc.ui.kit.frame.KitTopBarExit
import io.github.eslamasabry.oc.ui.kit.icon.KitIcons
import io.github.eslamasabry.oc.ui.kit.modal.KitConfirm
import io.github.eslamasabry.oc.ui.kit.modal.KitConfirmKind
import io.github.eslamasabry.oc.ui.kit.modal.KitConfirmSpec
import io.github.eslamasabry.oc.ui.kit.modal.KitConsequence
import io.github.eslamasabry.oc.ui.kit.modal.KitConsequenceMark
import io.github.eslamasabry.oc.ui.kit.row.KitExpandRow
import io.github.eslamasabry.oc.ui.kit.row.KitRow
import io.github.eslamasabry.oc.ui.kit.row.KitRowGroup
import io.github.eslamasabry.oc.ui.kit.row.KitRowLeading
import io.github.eslamasabry.oc.ui.kit.row.KitRowTrailing
import io.github.eslamasabry.oc.ui.kit.state.*
import io.github.eslamasabry.oc.ui.kit.state.KitErrorNotice
import io.github.eslamasabry.oc.ui.kit.state.KitNotice
import io.github.eslamasabry.oc.ui.kit.theme.LocalKitTokens
import io.github.eslamasabry.oc.ui.words.res.*
import io.github.eslamasabry.oc.ui.words.res.Res
import io.github.eslamasabry.oc.ui.words.res.commonRetry
import io.github.eslamasabry.oc.ui.words.res.kitTopBarBack
import io.github.eslamasabry.oc.ui.words.res.linuxMgrCleanBody
import io.github.eslamasabry.oc.ui.words.res.linuxMgrCleanDone
import io.github.eslamasabry.oc.ui.words.res.linuxMgrCleanKept
import io.github.eslamasabry.oc.ui.words.res.linuxMgrCleanNone
import io.github.eslamasabry.oc.ui.words.res.linuxMgrCleanNothing
import io.github.eslamasabry.oc.ui.words.res.linuxMgrFreeUp
import io.github.eslamasabry.oc.ui.words.res.linuxMgrLoadFailedTitle
import io.github.eslamasabry.oc.ui.words.res.linuxMgrMeasuring
import io.github.eslamasabry.oc.ui.words.res.linuxMgrStorageTitle
import io.github.eslamasabry.oc.ui.words.res.linuxMgrStorageTotal
import io.github.eslamasabry.oc.ui.words.res.linuxStorageScanLog
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownCleanable
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownProtected
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownShare
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownSubtitle
import io.github.eslamasabry.oc.ui.words.res.storageBreakdownTitle
import io.github.eslamasabry.oc.ui.words.res.termuxStorageBytesB
import io.github.eslamasabry.oc.ui.words.res.termuxStorageBytesGb
import io.github.eslamasabry.oc.ui.words.res.termuxStorageBytesKb
import io.github.eslamasabry.oc.ui.words.res.termuxStorageBytesMb
import io.github.eslamasabry.oc.ui.words.res.workspaceDismissNotice
import org.jetbrains.compose.resources.stringResource

/**
 * LinuxRoute.Storage (Flutter LinuxStoragePage): the total, where it goes by category (projects say
 * they are never cleared from here), then "Free up space" with one row per safe cleanup and what it
 * would give back now. Each cleanup asks first and then says what it freed.
 */
@Composable
public fun LinuxStorageScreen(state: LinuxStorageUi, actions: LinuxStorageActions) {
    LifecycleStartEffect(actions) {
        actions.shown(true)
        onStopOrDispose { actions.shown(false) }
    }
    KitScreen(
        topBar = {
            KitTopBar(
                title = stringResource(Res.string.linuxMgrStorageTitle),
                exit = KitTopBarExit.Back,
                exitLabel = stringResource(Res.string.kitTopBarBack),
                onExit = actions::back,
            )
        },
        width = KitScreenWidth.Reading,
        loading = state.loading || state.cleaning != null,
        loadingLabel = stringResource(Res.string.linuxMgrMeasuring),
        edges = KitScreenEdges.Bleed,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(kitPageScrollState())) {
            if (state.report == null) {
                if (state.loading) KitSkeletonRows()
                else
                    KitStateView(
                        KitStateKind.Error,
                        stringResource(Res.string.linuxMgrLoadFailedTitle),
                        body = state.problem?.words(),
                        primary = KitAction(stringResource(Res.string.commonRetry), actions::retry),
                    )
            } else {
            // No early return out of this block: the rest of the page is the else branch.
            state.problem?.let { problem ->
                KitErrorNotice(
                    title = stringResource(Res.string.linuxMgrLoadFailedTitle),
                    message = problem.words(),
                    retry = KitLineAction(stringResource(Res.string.commonRetry), actions::retry),
                )
            }
            val dismiss =
                KitLineAction(stringResource(Res.string.workspaceDismissNotice), actions::dismiss)
            when (val result = state.result) {
                is CleanupResult.Freed ->
                    KitNotice(
                        message =
                            stringResource(Res.string.linuxMgrCleanDone, storageSize(result.bytes)),
                        tone = StatusTone.Ok,
                        dismiss = dismiss,
                    )
                CleanupResult.Nothing ->
                    KitNotice(
                        message = stringResource(Res.string.linuxMgrCleanNothing),
                        dismiss = dismiss,
                    )
                null -> Unit
            }
            state.actProblem?.let {
                KitNotice(message = it.words(), tone = StatusTone.Failure, dismiss = dismiss)
            }
            state.report?.let { report ->
                val totalBytes = report.total.coerceAtLeast(1L)
                val slices =
                    LinuxStorageCategory.entries.mapIndexed { index, category ->
                        val bytes = report.of(category)
                        KitStorageSliceUi(
                            id = category.name,
                            label = category.title(),
                            sizeLabel = storageSize(bytes),
                            bytes = bytes,
                            fraction = (bytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f),
                            detail = category.detail(),
                            protected = category in LinuxStorage.protectedCategories,
                            colorIndex = index,
                        )
                    }
                val shareTemplate = stringResource(Res.string.storageBreakdownShare)
                KitStorageBreakdownPanel(
                    title = stringResource(Res.string.storageBreakdownTitle),
                    subtitle = stringResource(Res.string.storageBreakdownSubtitle),
                    totalLabel = storageSize(report.total),
                    slices = slices,
                    protectedLabel = stringResource(Res.string.storageBreakdownProtected),
                    cleanableLabel = stringResource(Res.string.storageBreakdownCleanable),
                    shareFormatter = { pct -> shareTemplate.replace("%1\$d", pct.toString()) },
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
                )
                val offered =
                    LinuxStorage.cleanups.filter {
                        (state.cleanable[it.id] ?: 0L) >= 1024L || state.cleaning == it.id
                    } // F: lib/ui/screens/linux_manager/linux_storage_page.dart:231
                KitRowGroup(
                    label = stringResource(Res.string.linuxMgrFreeUp),
                    leadingTiles = true,
                ) {
                    if (offered.isEmpty())
                        KitText(
                            stringResource(
                                if (state.cleanable.size < LinuxStorage.cleanups.size)
                                    Res.string.linuxMgrMeasuring
                                else Res.string.linuxMgrCleanNone
                            ),
                            modifier =
                                Modifier.padding(horizontal = LocalKitTokens.current.gutter.dp),
                            role = TypeRole.Secondary,
                        )
                    offered.forEach { action ->
                        val bytes = state.cleanable[action.id]
                        val cleaning = state.cleaning == action.id
                        KitRow(
                            title = action.id.title(),
                            leading = KitRowLeading.Glyph(KitIcons.delete),
                            supporting = action.id.detail(),
                            supportingMaxLines = 2,
                            trailing =
                                when {
                                    cleaning || bytes == null ->
                                        KitRowTrailing.Value(
                                            stringResource(Res.string.linuxMgrMeasuring),
                                            chevron = false,
                                        )
                                    bytes <= 0L ->
                                        KitRowTrailing.Value(
                                            stringResource(Res.string.linuxMgrCleanNone),
                                            chevron = false,
                                        )
                                    else -> KitRowTrailing.Value(storageSize(bytes), chevron = true)
                                },
                            enabled =
                                !cleaning && bytes != null && bytes > 0L && state.cleaning == null,
                            disabledReason = stringResource(Res.string.linuxMgrCleanNone),
                            onClick = { actions.askCleanup(action.id) },
                        )
                    }
                }
                if (state.scan.headings.isNotEmpty()) {
                    var scanDetails by remember { mutableStateOf(false) }
                    KitExpandRow(
                        stringResource(Res.string.linuxStorageScanLog),
                        scanDetails,
                        onExpandedChange = { scanDetails = it },
                    ) {
                        KitDetailsFold(
                            label = stringResource(Res.string.kitDetails),
                            copyLabel = stringResource(Res.string.kitCopyDetails),
                            notes = buildList {
                                for (heading in state.scan.headings) add(heading.title())
                            },
                        )
                    }
                }
                KitButton(
                    stringResource(Res.string.workRefresh),
                    actions::retry,
                    role = KitButtonRole.Tertiary,
                )
            }
            }
        }
        val ask = state.confirm
        KitConfirm(
            spec =
                ask?.let {
                    KitConfirmSpec(
                        title = it.id.ask(),
                        confirmLabel = it.id.title(),
                        kind = KitConfirmKind.Destructive,
                        body = stringResource(Res.string.linuxMgrCleanBody, storageSize(it.bytes)),
                        consequenceItems =
                            listOf(
                                KitConsequence(
                                    stringResource(Res.string.linuxMgrCleanKept),
                                    KitConsequenceMark.Kept,
                                )
                            ),
                    )
                },
            onConfirm = actions::confirm,
            onCancel = actions::dismiss,
        )
    }
}

@Composable
private fun storageSize(bytes: Long): String {
    val amount = io.github.eslamasabry.oc.feature.linux.presentation.LinuxSize.storage(bytes)
    val unit =
        when (amount.unit) {
            io.github.eslamasabry.oc.feature.linux.presentation.StorageByteUnit.B ->
                Res.string.termuxStorageBytesB
            io.github.eslamasabry.oc.feature.linux.presentation.StorageByteUnit.KB ->
                Res.string.termuxStorageBytesKb
            io.github.eslamasabry.oc.feature.linux.presentation.StorageByteUnit.MB ->
                Res.string.termuxStorageBytesMb
            io.github.eslamasabry.oc.feature.linux.presentation.StorageByteUnit.GB ->
                Res.string.termuxStorageBytesGb
        }
    return "⁦${stringResource(unit, amount.number)}⁩"
}
