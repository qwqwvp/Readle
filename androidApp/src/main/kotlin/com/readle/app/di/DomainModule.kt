package com.readle.app.di

import com.readle.app.analysis.BubbleDetector
import com.readle.app.analysis.PanelDetector
import org.koin.dsl.module

/**
 * Domain-level Koin module: detectors, services, use cases.
 */
val domainModule = module {
    single { BubbleDetector() }
    single { PanelDetector() }
}
