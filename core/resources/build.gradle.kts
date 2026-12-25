/*
 *  This file is part of AndroidIDE.
 *
 *  AndroidIDE is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  AndroidIDE is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *   along with AndroidIDE.  If not, see <https://www.gnu.org/licenses/>.
 */


import com.itsaky.androidide.build.config.BuildConfig
import java.util.Base64

plugins {
  id("com.android.library")
}



android {
  namespace = "${BuildConfig.packageName}.resources"
}

dependencies {
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.preference)
  implementation(libs.androidx.splashscreen)
  implementation(libs.google.material)
}
// AndroidIDE-SJH: the launcher icon and home logo are the owner's own artwork,
// stored as base64 text (brand/*.png.b64) and decoded into generated resources
// at build time so the exact image is used instead of a redrawn vector.
val sjhIconResDir = layout.buildDirectory.dir("generated/sjhIconRes")
val decodeSjhIcon by tasks.registering {
  val iconB64 = layout.projectDirectory.file("brand/sjh_icon.png.b64")
  val logoB64 = layout.projectDirectory.file("brand/sjh_logo.png.b64")
  inputs.files(iconB64, logoB64)
  outputs.dir(sjhIconResDir)
  doLast {
    val resDir = sjhIconResDir.get().asFile
    val mipmapDir = resDir.resolve("mipmap-xxxhdpi").apply { mkdirs() }
    val drawableDir = resDir.resolve("drawable-nodpi").apply { mkdirs() }
    val decoder = Base64.getMimeDecoder()
    mipmapDir.resolve("sjh_icon.png")
      .writeBytes(decoder.decode(iconB64.asFile.readText()))
    drawableDir.resolve("sjh_logo.png")
      .writeBytes(decoder.decode(logoB64.asFile.readText()))
  }
}
android {
  sourceSets {
    getByName("main") {
      res.srcDir(sjhIconResDir)
    }
  }
}
tasks.named("preBuild") { dependsOn(decodeSjhIcon) }
