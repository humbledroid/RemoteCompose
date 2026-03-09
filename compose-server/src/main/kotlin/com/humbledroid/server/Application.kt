package com.humbledroid.server

import androidx.compose.remote.core.operations.layout.managers.TextLayout
import androidx.compose.remote.creation.JvmRcPlatformServices
import androidx.compose.remote.creation.RemoteComposeContext
import androidx.compose.remote.creation.actions.HostAction
import androidx.compose.remote.creation.modifiers.RecordingModifier
import androidx.compose.remote.creation.modifiers.RoundedRectShape
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.netty.EngineMain
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.awt.Color

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    configureRouting()
}

fun Application.configureRouting() {
    routing {
        get("/remote-compose") {
            val bytes: ByteArray = generateRemoteComposeDocument()
            call.respondBytes(bytes, ContentType.Application.OctetStream)
        }
    }
}

private fun generateRemoteComposeDocument(): ByteArray {
    return RemoteComposeContext(
        width = 200,
        height = 400,
        contentDescription = "A remote compose layout",
        apiLevel = 6,
        profiles = 0,
        platform = JvmRcPlatformServices(),
    ) {
        root {
            column(
                modifier = RecordingModifier()
                    .fillMaxSize()
                    .padding(16)
            ) {
                text(
                    "Hello, Remote Compose!"
                )
                text(
                    "Hello, Remote Compose! 1"
                )
                text(
                    "Hello, Remote Compose! 2"
                )
                text(
                    "Hello, Remote Compose! 3"
                )
                text(
                    "Hello, Remote Compose! 4"
                )

                box(
                    modifier = RecordingModifier().size(16)
                )

                row(
                    modifier = RecordingModifier()
                        .fillMaxWidth()
                        .spacedBy(16f)
                ) {
                    box(
                        modifier = RecordingModifier()
                            .horizontalWeight(1f)
                            .clip(
                                RoundedRectShape(
                                    16f,
                                    16f,
                                    16f,
                                    16f
                                )
                            )
                            .background(Color.BLUE.rgb)
                            .onClick(HostAction(12345))
                    ) {
                        text(
                            "Button Left",
                            modifier = Modifier.fillMaxWidth().padding(16),
                            textAlign = TextLayout.TEXT_ALIGN_CENTER
                        )
                    }

                    box(
                        modifier = RecordingModifier()
                            .horizontalWeight(1f)
                            .clip(
                                RoundedRectShape(
                                    16f,
                                    16f,
                                    16f,
                                    16f
                                )

                            )
                            .background(Color.YELLOW.rgb)
                            .onClick(HostAction(12345))
                    ) {
                        text(
                            "Button Right",
                            modifier = Modifier.fillMaxWidth().padding(16),
                            textAlign = TextLayout.TEXT_ALIGN_CENTER
                        )
                    }
                }

                box(
                    modifier = RecordingModifier().size(16)
                )

                box(
                    modifier = RecordingModifier()
                        .fillMaxWidth()
                        .clip(
                            RoundedRectShape(
                                16f,
                                16f,
                                16f,
                                16f
                            )
                        )
                        .background(Color.RED.rgb)
                        .onClick(HostAction(12345))
                ) {
                    text(
                        "Button",
                        modifier = Modifier.fillMaxWidth().padding(16),
                        textAlign = TextLayout.TEXT_ALIGN_CENTER
                    )
                }
            }
        }
    }.buffer()
}
