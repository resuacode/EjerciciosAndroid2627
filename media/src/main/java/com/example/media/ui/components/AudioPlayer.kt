package com.example.media.ui.components

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.media.R

@Composable
fun AudioPlayer(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val mediaPlayer = remember { MediaPlayer.create(context, R.raw.audio) }

    DisposableEffect(Unit) {
        onDispose { mediaPlayer.release() } // Liberar el recurso al salir de la pantalla
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nuestro audio:")
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { mediaPlayer.start() }
            ) {
                Text("Play")
            }
            Button(
                onClick = { mediaPlayer.pause() }
            ) {
                Text("Pause")
            }
            Button(
                onClick = {
                    // mediaPlayer.stop()
                    // obliga a volver a llamar a prepare() para poder volver a reproducir el audio
                    mediaPlayer.pause()
                    mediaPlayer.seekTo(0)
                }
            ) {
                Text("Stop")
            }
        }
    }
}