/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.app.template

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.ApplicationProductFlavor
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.ProductFlavor

@Suppress("EnumEntryName")
enum class FlavorDimension {
    contentType
}

// Flavors: demo y prod. Solo cambia la URL; la lógica es idéntica.
@Suppress("EnumEntryName")
enum class NiaFlavor(val dimension: FlavorDimension, val applicationIdSuffix: String? = null) {
    demo(FlavorDimension.contentType, applicationIdSuffix = ".demo"),
    prod(FlavorDimension.contentType),
}

fun configureFlavors(
    commonExtension: CommonExtension<*, *, *, *, *, *>,
    flavorConfigurationBlock: ProductFlavor.(flavor: NiaFlavor) -> Unit = {},
) {
    commonExtension.apply {
        buildFeatures.apply { buildConfig = true }
        // Añade la dimensión "contentType"
        FlavorDimension.values().forEach { flavorDimension ->
            flavorDimensions += flavorDimension.name
        }

        productFlavors {
            NiaFlavor.values().forEach { niaFlavor ->
                register(niaFlavor.name) {
                    // Asigna la dimensión
                    dimension = niaFlavor.dimension.name

                    // ✅ Campos por flavor (idénticos salvo la URL)
                    when (niaFlavor) {
                        NiaFlavor.demo -> {
                            buildConfigField("String", "API_BASE_URL", "\"https://demo.api.tu-dominio.com/\"")
                            buildConfigField("boolean", "USE_NETWORK", "true")
                            buildConfigField("boolean", "ENABLE_SYNC", "true")
                        }
                        NiaFlavor.prod -> {
                            buildConfigField("String", "API_BASE_URL", "\"https://api.tu-dominio.com/\"")
                            buildConfigField("boolean", "USE_NETWORK", "true")
                            buildConfigField("boolean", "ENABLE_SYNC", "true")
                        }
                    }

                    // Permite que el módulo añada config adicional si lo desea
                    flavorConfigurationBlock(this, niaFlavor)

                    // Sufijo de applicationId solo para módulos "application"
                    if (this@apply is ApplicationExtension && this is ApplicationProductFlavor) {
                        if (niaFlavor.applicationIdSuffix != null) {
                            applicationIdSuffix = niaFlavor.applicationIdSuffix
                        }
                    }
                }
            }
        }
    }
}
