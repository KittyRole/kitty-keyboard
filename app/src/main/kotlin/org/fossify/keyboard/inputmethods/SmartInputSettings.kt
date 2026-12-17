package org.fossify.keyboard.inputmethods

import org.fossify.keyboard.helpers.Config

/**
 * The [SmartInputFeature]s turned on for one keyboard language, as every language's input handler
 * receives them. [learning] is also off for fields that ask not to learn, such as incognito tabs.
 */
data class SmartInputSettings(
    val predictions: Boolean = true,
    val autocorrect: Boolean = true,
    val learning: Boolean = true,
) {
    companion object {
        fun from(config: Config, language: Int, isLearningAllowedByField: Boolean) = SmartInputSettings(
            predictions = config.isSmartInputOn(SmartInputFeature.PREDICTIONS, language),
            autocorrect = config.isSmartInputOn(SmartInputFeature.AUTOCORRECT, language),
            learning = config.isSmartInputOn(SmartInputFeature.LEARNING, language) && isLearningAllowedByField,
        )
    }
}
