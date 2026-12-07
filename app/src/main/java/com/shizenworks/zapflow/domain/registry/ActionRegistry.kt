package com.shizenworks.zapflow.domain.registry

import com.shizenworks.zapflow.domain.actions.ActionCategory
import com.shizenworks.zapflow.domain.actions.ActionDefinition
import com.shizenworks.zapflow.domain.actions.ActionExecutor
import com.shizenworks.zapflow.domain.actions.ActionParamSchema
import com.shizenworks.zapflow.domain.actions.executors.AskForInputExecutor
import com.shizenworks.zapflow.domain.actions.executors.CopyToClipboardExecutor
import com.shizenworks.zapflow.domain.actions.executors.GetCurrentDateExecutor
import com.shizenworks.zapflow.domain.actions.executors.GetVariableExecutor
import com.shizenworks.zapflow.domain.actions.executors.IfOtherwiseExecutor
import com.shizenworks.zapflow.domain.actions.executors.OpenAppExecutor
import com.shizenworks.zapflow.domain.actions.executors.OpenUrlExecutor
import com.shizenworks.zapflow.domain.actions.executors.RepeatExecutor
import com.shizenworks.zapflow.domain.actions.executors.SetVariableExecutor
import com.shizenworks.zapflow.domain.actions.executors.SetVolumeExecutor
import com.shizenworks.zapflow.domain.actions.executors.ShareTextExecutor
import com.shizenworks.zapflow.domain.actions.executors.ShowAlertExecutor
import com.shizenworks.zapflow.domain.actions.executors.ShowNotificationExecutor
import com.shizenworks.zapflow.domain.actions.executors.TextExecutor
import com.shizenworks.zapflow.domain.actions.executors.ToggleFlashlightExecutor
import com.shizenworks.zapflow.domain.actions.executors.WaitExecutor
import com.shizenworks.zapflow.domain.model.ActionParam
import com.shizenworks.zapflow.domain.model.ActionType
import com.shizenworks.zapflow.domain.model.ShortcutColorToken

class ActionRegistry {
    private data class Entry(
        val definition: ActionDefinition,
        val executor: ActionExecutor,
    )

    private val entries: Map<ActionType, Entry> = listOf(
        Entry(
            ActionDefinition(
                type = ActionType.TEXT,
                title = "Text",
                subtitle = "Passes the specified text to the next action.",
                category = ActionCategory.TEXT,
                iconName = "doc.text",
                colorToken = ShortcutColorToken.Yellow,
                defaultParams = mapOf("text" to ActionParam.TextValue("")),
                paramSchemas = listOf(
                    ActionParamSchema.Text("text", "Text", placeholder = "Enter text (use {prev} or {var})", multiline = true)
                ),
            ),
            TextExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.ASK_FOR_INPUT,
                title = "Ask for Input",
                subtitle = "Prompts the user for text during execution.",
                category = ActionCategory.SCRIPTING,
                iconName = "questionmark.circle",
                colorToken = ShortcutColorToken.Blue,
                defaultParams = mapOf(
                    "prompt" to ActionParam.TextValue("Enter input"),
                    "defaultValue" to ActionParam.TextValue(""),
                ),
                paramSchemas = listOf(
                    ActionParamSchema.Text("prompt", "Prompt", placeholder = "Question to ask"),
                    ActionParamSchema.Text("defaultValue", "Default", placeholder = "Optional default answer"),
                ),
            ),
            AskForInputExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.SHOW_ALERT,
                title = "Show Alert",
                subtitle = "Displays a dialog with a title and message.",
                category = ActionCategory.SCRIPTING,
                iconName = "exclamationmark.triangle",
                colorToken = ShortcutColorToken.Orange,
                defaultParams = mapOf(
                    "title" to ActionParam.TextValue("ZapFlow"),
                    "message" to ActionParam.TextValue("{prev}"),
                ),
                paramSchemas = listOf(
                    ActionParamSchema.Text("title", "Title", placeholder = "Alert title"),
                    ActionParamSchema.Text("message", "Message", placeholder = "Leave blank or use {prev}", multiline = true),
                ),
            ),
            ShowAlertExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.SHOW_NOTIFICATION,
                title = "Show Notification",
                subtitle = "Posts a local Android notification.",
                category = ActionCategory.UTILITIES,
                iconName = "bell",
                colorToken = ShortcutColorToken.Red,
                defaultParams = mapOf(
                    "title" to ActionParam.TextValue("ZapFlow"),
                    "body" to ActionParam.TextValue("{prev}"),
                ),
                paramSchemas = listOf(
                    ActionParamSchema.Text("title", "Title", placeholder = "Notification title"),
                    ActionParamSchema.Text("body", "Body", placeholder = "Notification body"),
                ),
            ),
            ShowNotificationExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.SET_VARIABLE,
                title = "Set Variable",
                subtitle = "Saves a value into a named variable.",
                category = ActionCategory.SCRIPTING,
                iconName = "tray.and.arrow.down",
                colorToken = ShortcutColorToken.Purple,
                defaultParams = mapOf(
                    "name" to ActionParam.TextValue("myVar"),
                    "value" to ActionParam.TextValue(""),
                ),
                paramSchemas = listOf(
                    ActionParamSchema.Text("name", "Variable Name", placeholder = "e.g. greeting"),
                    ActionParamSchema.Text("value", "Value", placeholder = "Blank uses previous output"),
                ),
            ),
            SetVariableExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.GET_VARIABLE,
                title = "Get Variable",
                subtitle = "Loads a saved variable as the current output.",
                category = ActionCategory.SCRIPTING,
                iconName = "tray.and.arrow.up",
                colorToken = ShortcutColorToken.Purple,
                defaultParams = mapOf("name" to ActionParam.TextValue("myVar")),
                paramSchemas = listOf(
                    ActionParamSchema.Text("name", "Variable Name", placeholder = "e.g. greeting"),
                ),
            ),
            GetVariableExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.IF_OTHERWISE,
                title = "If / Otherwise",
                subtitle = "Branches execution based on a condition.",
                category = ActionCategory.SCRIPTING,
                iconName = "arrow.branch",
                colorToken = ShortcutColorToken.Indigo,
                defaultParams = mapOf(
                    "input" to ActionParam.TextValue(""),
                    "condition" to ActionParam.ChoiceValue("Equals"),
                    "value" to ActionParam.TextValue(""),
                ),
                paramSchemas = listOf(
                    ActionParamSchema.Text("input", "Input", placeholder = "Blank checks previous output"),
                    ActionParamSchema.Choice("condition", "Condition", listOf("Equals", "Contains", "Greater Than", "Is Empty", "Is Not Empty")),
                    ActionParamSchema.Text("value", "Compare To", placeholder = "Target value"),
                ),
                supportsChildren = true,
                supportsElse = true,
            ),
            IfOtherwiseExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.REPEAT,
                title = "Repeat",
                subtitle = "Repeats nested actions a fixed number of times.",
                category = ActionCategory.SCRIPTING,
                iconName = "repeat",
                colorToken = ShortcutColorToken.Indigo,
                defaultParams = mapOf("count" to ActionParam.NumberValue(3)),
                paramSchemas = listOf(
                    ActionParamSchema.Stepper("count", "Repeat Count", range = 1..50, unit = "times"),
                ),
                supportsChildren = true,
            ),
            RepeatExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.WAIT,
                title = "Wait",
                subtitle = "Pauses the workflow for a number of seconds.",
                category = ActionCategory.SCRIPTING,
                iconName = "clock",
                colorToken = ShortcutColorToken.Slate,
                defaultParams = mapOf("seconds" to ActionParam.NumberValue(1)),
                paramSchemas = listOf(
                    ActionParamSchema.Stepper("seconds", "Duration", range = 1..60, unit = "s"),
                ),
            ),
            WaitExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.OPEN_URL,
                title = "Open URL",
                subtitle = "Opens a web link in the default browser.",
                category = ActionCategory.SHARING,
                iconName = "safari",
                colorToken = ShortcutColorToken.Blue,
                defaultParams = mapOf("url" to ActionParam.TextValue("https://")),
                paramSchemas = listOf(
                    ActionParamSchema.Text("url", "URL", placeholder = "https://example.com"),
                ),
            ),
            OpenUrlExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.OPEN_APP,
                title = "Open App",
                subtitle = "Launches an installed app by package name.",
                category = ActionCategory.DEVICE,
                iconName = "app.badge",
                colorToken = ShortcutColorToken.Teal,
                defaultParams = mapOf("packageName" to ActionParam.TextValue("com.android.settings")),
                paramSchemas = listOf(
                    ActionParamSchema.Text("packageName", "Package Name", placeholder = "com.android.settings"),
                ),
            ),
            OpenAppExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.COPY_TO_CLIPBOARD,
                title = "Copy to Clipboard",
                subtitle = "Copies text or the previous output to clipboard.",
                category = ActionCategory.UTILITIES,
                iconName = "doc.on.clipboard",
                colorToken = ShortcutColorToken.Green,
                defaultParams = mapOf("text" to ActionParam.TextValue("")),
                paramSchemas = listOf(
                    ActionParamSchema.Text("text", "Text", placeholder = "Blank copies previous output"),
                ),
            ),
            CopyToClipboardExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.SET_VOLUME,
                title = "Set Volume",
                subtitle = "Adjusts the device media volume level.",
                category = ActionCategory.DEVICE,
                iconName = "speaker.wave.2",
                colorToken = ShortcutColorToken.Pink,
                defaultParams = mapOf("level" to ActionParam.FloatValue(0.5f)),
                paramSchemas = listOf(
                    ActionParamSchema.Slider("level", "Media Volume", min = 0f, max = 1f),
                ),
            ),
            SetVolumeExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.TOGGLE_FLASHLIGHT,
                title = "Toggle Flashlight",
                subtitle = "Turns the device camera torch on or off.",
                category = ActionCategory.DEVICE,
                iconName = "flashlight.on.fill",
                colorToken = ShortcutColorToken.Yellow,
                defaultParams = mapOf("enabled" to ActionParam.BooleanValue(true)),
                paramSchemas = listOf(
                    ActionParamSchema.Switch("enabled", "Turn On"),
                ),
            ),
            ToggleFlashlightExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.GET_CURRENT_DATE,
                title = "Get Current Date",
                subtitle = "Formats the current date and time as text.",
                category = ActionCategory.TEXT,
                iconName = "calendar",
                colorToken = ShortcutColorToken.Red,
                defaultParams = mapOf("format" to ActionParam.ChoiceValue("Medium")),
                paramSchemas = listOf(
                    ActionParamSchema.Choice("format", "Format", listOf("Short", "Medium", "ISO")),
                ),
            ),
            GetCurrentDateExecutor(),
        ),
        Entry(
            ActionDefinition(
                type = ActionType.SHARE_TEXT,
                title = "Share Text",
                subtitle = "Opens the system share sheet with text.",
                category = ActionCategory.SHARING,
                iconName = "square.and.arrow.up",
                colorToken = ShortcutColorToken.Blue,
                defaultParams = mapOf("text" to ActionParam.TextValue("")),
                paramSchemas = listOf(
                    ActionParamSchema.Text("text", "Text", placeholder = "Blank shares previous output"),
                ),
            ),
            ShareTextExecutor(),
        ),
    ).associateBy { it.definition.type }

    fun allDefinitions(): List<ActionDefinition> = entries.values.map { it.definition }

    fun definitionFor(type: ActionType): ActionDefinition =
        entries.getValue(type).definition

    fun executorFor(type: ActionType): ActionExecutor =
        entries.getValue(type).executor
}
