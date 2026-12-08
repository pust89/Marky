package com.pustovit.marky.feature.tasks.presentation.picker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import com.pustovit.marky.feature.tasks.domain.CalendarDay
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateComponents
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.UIApplication
import platform.UIKit.UIButton
import platform.UIKit.UIButtonTypeSystem
import platform.UIKit.UIColor
import platform.UIKit.UIControlEventTouchUpInside
import platform.UIKit.UIControlStateNormal
import platform.UIKit.UIDatePicker
import platform.UIKit.UIDatePickerMode
import platform.UIKit.UIDatePickerStyle
import platform.UIKit.UIModalPresentationPageSheet
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.darwin.NSObject
import platform.objc.sel_registerName

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberDatePicker(
    minimum: CalendarDay,
    onDate: (CalendarDay) -> Unit,
): DatePickerLauncher {
    val onDateState = rememberUpdatedState(onDate)
    val minimumState = rememberUpdatedState(minimum)
    return remember {
        val hosts = mutableListOf<DatePickerHost>()
        DatePickerLauncher {
            val presenter = topViewController() ?: return@DatePickerLauncher
            lateinit var host: DatePickerHost
            host = DatePickerHost(
                minimum = minimumState.value.toNsDate(),
                initial = minimumState.value.toNsDate(),
                onFinished = { date ->
                    hosts.remove(host)
                    if (date != null) onDateState.value(date.toCalendarDay())
                },
            )
            hosts += host
            presenter.presentViewController(host.controller, animated = true, completion = null)
        }
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class DatePickerHost(
    minimum: NSDate,
    initial: NSDate,
    private val onFinished: (NSDate?) -> Unit,
) : NSObject() {
    val controller = UIViewController(nibName = null, bundle = null)
    private val picker = UIDatePicker()

    init {
        val view = controller.view
        view.backgroundColor = UIColor.whiteColor
        picker.datePickerMode = UIDatePickerMode.UIDatePickerModeDate
        picker.preferredDatePickerStyle = UIDatePickerStyle.UIDatePickerStyleInline
        picker.minimumDate = minimum
        picker.setDate(initial, animated = false)
        picker.translatesAutoresizingMaskIntoConstraints = false
        val cancel = textButton("Cancel", "cancelPressed")
        val done = textButton("Done", "donePressed")
        view.addSubview(cancel)
        view.addSubview(done)
        view.addSubview(picker)
        controller.modalPresentationStyle = UIModalPresentationPageSheet
        NSLayoutConstraint.activateConstraints(
            listOf(
                cancel.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor, constant = 20.0),
                cancel.topAnchor.constraintEqualToAnchor(view.topAnchor, constant = 16.0),
                done.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor, constant = -20.0),
                done.centerYAnchor.constraintEqualToAnchor(cancel.centerYAnchor),
                picker.topAnchor.constraintEqualToAnchor(cancel.bottomAnchor, constant = 8.0),
                picker.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor),
                picker.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor),
            ),
        )
    }

    @ObjCAction
    fun cancelPressed() {
        onFinished(null)
        controller.dismissViewControllerAnimated(true, null)
    }

    @ObjCAction
    fun donePressed() {
        onFinished(picker.date)
        controller.dismissViewControllerAnimated(true, null)
    }

    private fun textButton(title: String, action: String): UIButton {
        val button = UIButton.buttonWithType(UIButtonTypeSystem)
        button.setTitle(title, forState = UIControlStateNormal)
        button.translatesAutoresizingMaskIntoConstraints = false
        button.addTarget(
            target = this,
            action = sel_registerName(action),
            forControlEvents = UIControlEventTouchUpInside,
        )
        return button
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun CalendarDay.toNsDate(): NSDate {
    val components = NSDateComponents()
    components.year = year.toLong()
    components.month = month.toLong()
    components.day = day.toLong()
    components.hour = 12
    return NSCalendar.currentCalendar.dateFromComponents(components) ?: NSDate()
}

@OptIn(ExperimentalForeignApi::class)
private fun NSDate.toCalendarDay(): CalendarDay {
    val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
    val parts = NSCalendar.currentCalendar.components(units, this)
    return CalendarDay(
        year = parts.year.toInt(),
        month = parts.month.toInt(),
        day = parts.day.toInt(),
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun topViewController(): UIViewController? {
    val application = UIApplication.sharedApplication
    val keyWindow = application.connectedScenes
        .asSequence()
        .mapNotNull { it as? UIWindowScene }
        .flatMap { scene -> scene.windows.asSequence() }
        .mapNotNull { it as? UIWindow }
        .firstOrNull { it.isKeyWindow() }
        ?: application.keyWindow
    var controller = keyWindow?.rootViewController ?: return null
    while (controller.presentedViewController != null) {
        controller = controller.presentedViewController ?: break
    }
    return controller
}
