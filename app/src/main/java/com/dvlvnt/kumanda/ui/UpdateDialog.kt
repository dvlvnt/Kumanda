package com.dvlvnt.kumanda.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dvlvnt.kumanda.L
import com.dvlvnt.kumanda.UpdateState
import com.dvlvnt.kumanda.Updater

/**
 * Ana ekranda (kumanda veya kurulum ekranı üstünde) görünen güncelleme bildirimi.
 * Kullanıcı "Güncelle" ya da "Sonra" diyerek kendisi karar verir.
 */
@Composable
fun UpdateBanner(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val st by Updater.state.collectAsState()
    val dismissed by Updater.dismissed.collectAsState()
    val avail = st as? UpdateState.Available

    AnimatedVisibility(
        visible = avail != null && !dismissed,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier,
    ) {
        val info = avail?.info ?: return@AnimatedVisibility
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(K.Panel)
                .border(1.5.dp, K.Orange.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .padding(start = 12.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.SystemUpdate, null, tint = K.Orange, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(L("Yeni sürüm hazır", "New version ready", "Nowa wersja gotowa"), style = T.bodyB.copy(fontSize = 14.sp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "v${info.versionName}",
                        style = T.key.copy(color = Color.White, fontSize = 11.sp),
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(K.Orange).padding(horizontal = 7.dp, vertical = 1.dp),
                    )
                }
                if (info.notes.isNotBlank()) {
                    Text(info.notes, style = T.small, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(
                L("Güncelle", "Update", "Aktualizuj"),
                style = T.bodyB.copy(color = Color.White, fontSize = 13.sp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(K.Orange)
                    .clickable { Updater.downloadAndInstall(ctx, info) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
            IconButton(onClick = { Updater.dismiss() }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Close, L("Sonra", "Later", "Później"), tint = K.Soft, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Kullanıcı "Güncelle"ye bastıktan sonra indirme ve kurulum penceresi. */
@Composable
fun UpdatePrompt() {
    val ctx = LocalContext.current
    val st by Updater.state.collectAsState()
    val dismissed by Updater.dismissed.collectAsState()
    if (dismissed) return

    when (val s = st) {
        is UpdateState.Downloading -> AlertDialog(
            onDismissRequest = {},
            containerColor = K.Panel,
            title = { Text(L("Güncelleme indiriliyor…", "Downloading update…", "Pobieranie aktualizacji…"), style = T.h) },
            text = {
                Column(Modifier.fillMaxWidth()) {
                    Text("v${s.info.versionName}", style = T.small)
                    Spacer(Modifier.height(12.dp))
                    if (s.progress >= 0f) {
                        LinearProgressIndicator(
                            progress = { s.progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = K.Orange,
                            trackColor = K.KeyEdge.copy(alpha = 0.5f),
                            gapSize = 0.dp,
                            drawStopIndicator = {},
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("%${(s.progress * 100).toInt()}", style = T.bodyB.copy(color = K.Orange))
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = K.Orange,
                            trackColor = K.KeyEdge.copy(alpha = 0.5f),
                            gapSize = 0.dp,
                        )
                    }
                }
            },
            confirmButton = {},
        )

        is UpdateState.Ready -> AlertDialog(
            onDismissRequest = { Updater.dismiss() },
            containerColor = K.Panel,
            title = { Text(L("Kuruluma hazır", "Ready to install", "Gotowe do instalacji"), style = T.h) },
            text = {
                Text(
                    L("Kumanda v${s.info.versionName} indirildi. Kurulum ekranını açmak için “Yükle”ye bas.", "Kumanda v${s.info.versionName} has been downloaded. Tap “Install” to open the installer.", "Pobrano Kumanda v${s.info.versionName}. Kliknij „Zainstaluj”, aby otworzyć instalator."),
                    style = T.body,
                )
            },
            confirmButton = {
                TextButton(onClick = { Updater.install(ctx, s.file) }) {
                    Text(L("Yükle", "Install", "Zainstaluj"), style = T.bodyB.copy(color = K.Orange))
                }
            },
            dismissButton = {
                TextButton(onClick = { Updater.dismiss() }) {
                    Text(L("Kapat", "Close", "Zamknij"), style = T.bodyB.copy(color = K.Soft))
                }
            },
        )

        else -> {}
    }
}
