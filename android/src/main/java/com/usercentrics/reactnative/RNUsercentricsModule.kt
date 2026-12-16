package com.usercentrics.reactnative

import com.facebook.react.bridge.*
import com.usercentrics.sdk.UsercentricsDisposableEvent
import com.usercentrics.sdk.UsercentricsEvent
import com.usercentrics.reactnative.api.UsercentricsProxy
import com.usercentrics.reactnative.extensions.*
import com.usercentrics.sdk.UpdatedConsentPayload
import com.usercentrics.sdk.UsercentricsAnalyticsEventType
import com.usercentrics.sdk.models.settings.UsercentricsConsentType
import com.usercentrics.sdk.services.ageverification.ExperimentalAgeSignalsApi
import com.usercentrics.sdk.services.gpp.GppSectionChangePayload
import com.usercentrics.sdk.services.tcf.TCFDecisionUILayer

internal class RNUsercentricsModule(
    reactContext: ReactApplicationContext,
    private val usercentricsProxy: UsercentricsProxy,
    private val reactContextProvider: ReactContextProvider,
) : RNUsercentricsModuleSpec(reactContext) {
    private var gppSectionChangeSubscription: UsercentricsDisposableEvent<GppSectionChangePayload>? = null
    private var consentUpdatedSubscription: UsercentricsDisposableEvent<UpdatedConsentPayload>? = null

    // React Native tells addListener the event name, but removeListeners only how many listeners were removed. So the
    // listeners of all the events of this module are counted together (as RCTEventEmitter does on iOS) and the SDK
    // subscriptions stay until the last listener is removed.
    private var listenersCount = 0

    override fun getName() = NAME

    @ReactMethod
    override fun configure(options: ReadableMap) {
        val usercentricsOptions = options.usercentricsOptionsFromMap()
        usercentricsProxy.initialize(reactApplicationContext, usercentricsOptions)
    }

    @ReactMethod
    override fun isReady(promise: Promise) {
        usercentricsProxy.isReady({
            promise.resolve(it.toWritableMap())
        }, {
            promise.reject(it)
        })
    }

    @ReactMethod
    override fun showFirstLayer(options: ReadableMap?, promise: Promise) {
        runOnUiThread {
            try {
                val context = reactContextProvider.context()
                val bannerSettings = options?.bannerSettingsFromMap(context)

                val activity = reactContextProvider.activity()!!
                usercentricsProxy.showFirstLayer(
                    activity,
                    bannerSettings,
                    onLoginClicked = { url -> emitEvent(ON_LOGIN_CLICKED_EVENT, url) },
                    onSubscribeClicked = { url -> emitEvent(ON_SUBSCRIBE_CLICKED_EVENT, url) },
                    promise,
                )
            } catch (e: Exception) {
                promise.reject(e)
            }
        }
    }

    @ReactMethod
    override fun showSecondLayer(options: ReadableMap?, promise: Promise) {
        runOnUiThread {
            try {
                val context = reactContextProvider.context()
                val bannerSettings = options?.bannerSettingsFromMap(context)

                val activity = reactContextProvider.activity()!!
                usercentricsProxy.showSecondLayer(activity, bannerSettings, options.secondLayerTab(), promise)
            } catch (e: Exception) {
                promise.reject(e)
            }
        }
    }

    @ReactMethod
    override fun restoreUserSession(controllerId: String, promise: Promise) {
        usercentricsProxy.instance.restoreUserSession(controllerId, {
            promise.resolve(it.toWritableMap())
        }, {
            promise.reject(it)
        })
    }

    @ReactMethod
    override fun getControllerId(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getControllerId())
    }

    @ReactMethod
    override fun getABTestingVariant(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getABTestingVariant())
    }

    @ReactMethod
    override fun getDpsMetadata(templateId: String, promise: Promise) {
        val metadata = usercentricsProxy.instance.getDpsMetadata(templateId)
        if (metadata == null) {
            promise.resolve(null)
        } else {
            promise.resolve(metadata.toWritableMap())
        }
    }

    @ReactMethod
    override fun getConsents(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getConsents().toWritableArray())
    }

    @ReactMethod
    override fun getCMPData(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getCMPData().serialize())
    }

    @ReactMethod
    override fun getAdditionalConsentModeData(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getAdditionalConsentModeData().serialize())
    }

    @ReactMethod
    override fun setCMPId(id: Double) {
        usercentricsProxy.instance.setCMPId(id.toInt())
    }

    @ReactMethod
    override fun setABTestingVariant(variant: String) {
        usercentricsProxy.instance.setABTestingVariant(variant)
    }

    @ReactMethod
    override fun getTCFData(promise: Promise) {
        usercentricsProxy.instance.getTCFData {
            promise.resolve(it.serialize())
        }
    }

    @ReactMethod
    override fun getUserSessionData(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getUserSessionData())
    }

    @ReactMethod
    override fun getUSPData(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getUSPData().serialize())
    }

    @ReactMethod
    override fun getGPPData(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getGPPData().serializeGppData())
    }

    @ReactMethod
    override fun getGPPString(promise: Promise) {
        promise.resolve(usercentricsProxy.instance.getGPPString())
    }

    @ReactMethod
    override fun setGPPConsent(sectionName: String, fieldName: String, value: ReadableMap) {
        if (!value.hasKey("value")) return
        val parsedValue = if (value.getType("value") == ReadableType.Null) {
            null
        } else {
            readableMapValueToAny(value)
        }
        val safeValue = parsedValue ?: org.json.JSONObject.NULL
        usercentricsProxy.instance.setGPPConsent(sectionName, fieldName, safeValue)
    }

    @ReactMethod
    override fun changeLanguage(language: String, promise: Promise) {
        usercentricsProxy.instance.changeLanguage(language, {
            promise.resolve(null)
        }, {
            promise.reject(it)
        })
    }

    @ReactMethod
    override fun acceptAllForTCF(fromLayer: Double, consentType: Double, promise: Promise) {
        promise.resolve(
            usercentricsProxy.instance.acceptAllForTCF(
                TCFDecisionUILayer.values()[fromLayer.toInt()], UsercentricsConsentType.values()[consentType.toInt()]
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun acceptAll(consentType: Double, promise: Promise) {
        promise.resolve(
            usercentricsProxy.instance.acceptAll(
                UsercentricsConsentType.values()[consentType.toInt()]
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun denyAllForTCF(fromLayer: Double, consentType: Double, unsavedPurposeLIDecisions: ReadableArray, unsavedVendorLIDecisions: ReadableArray, promise: Promise) {
        promise.resolve(
            usercentricsProxy.instance.denyAllForTCF(
                TCFDecisionUILayer.values()[fromLayer.toInt()], UsercentricsConsentType.values()[consentType.toInt()], unsavedPurposeLIDecisions.deserializePurposeLIDecisionsMap(), unsavedVendorLIDecisions.deserializePurposeLIDecisionsMap()
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun denyAll(consentType: Double, promise: Promise) {
        promise.resolve(
            usercentricsProxy.instance.denyAll(
                UsercentricsConsentType.values()[consentType.toInt()]
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun saveDecisionsForTCF(
        tcfDecisions: ReadableMap,
        fromLayer: Double,
        saveDecisions: ReadableArray,
        consentType: Double,
        promise: Promise
    ) {
        promise.resolve(
            usercentricsProxy.instance.saveDecisionsForTCF(
                tcfDecisions.deserializeTCFUserDecisions(),
                TCFDecisionUILayer.values()[fromLayer.toInt()],
                saveDecisions.deserializeUserDecision(),
                UsercentricsConsentType.values()[consentType.toInt()]
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun saveDecisions(decisions: ReadableArray, consentType: Double, promise: Promise) {
        promise.resolve(
            usercentricsProxy.instance.saveDecisions(
                decisions.deserializeUserDecision(), UsercentricsConsentType.values()[consentType.toInt()]
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun saveOptOutForCCPA(isOptedOut: Boolean, consentType: Double, promise: Promise) {
        promise.resolve(
            usercentricsProxy.instance.saveOptOutForCCPA(
                isOptedOut, UsercentricsConsentType.values()[consentType.toInt()]
            ).toWritableArray()
        )
    }

    @ReactMethod
    override fun track(event: Double) {
        usercentricsProxy.instance.track(UsercentricsAnalyticsEventType.values()[event.toInt()])
    }

    @ReactMethod
    override fun clearUserSession(promise: Promise) {
        usercentricsProxy.instance.clearUserSession({
            promise.resolve(it.toWritableMap())
        }, {
            promise.reject(it)
        })
    }

    @ReactMethod
    override fun notifyLoginSuccess(promise: Promise) {
        usercentricsProxy.instance.notifyLoginSuccess({
            promise.resolve(null)
        }, {
            promise.reject(it)
        })
    }

    @ReactMethod
    override fun notifySubscribeSuccess(promise: Promise) {
        usercentricsProxy.instance.notifySubscribeSuccess({
            promise.resolve(null)
        }, {
            promise.reject(it)
        })
    }

    @ReactMethod
    override fun notifySubscriptionLapsed(promise: Promise) {
        usercentricsProxy.instance.notifySubscriptionLapsed({
            promise.resolve(null)
        }, {
            promise.reject(it)
        })
    }

    // Experimental, like the native age signal API it bridges. The request is only transported: the native layer checks
    // the ages and the label. Nothing in here logs the request or the decision, because they carry the ages.
    @OptIn(ExperimentalAgeSignalsApi::class)
    @ReactMethod
    override fun setAgeSignal(signal: ReadableMap, promise: Promise) {
        val request = signal.toAgeSignalRequest()
        if (request == null) {
            promise.reject(AGE_SIGNAL_ERROR_CODE, INVALID_AGE_SIGNAL_REQUEST_MESSAGE)
            return
        }

        usercentricsProxy.instance.setAgeSignal(request.toPublisherAgeSignal(), {
            promise.resolve(it.toWritableMap())
        }, {
            // The code of the malformed request above and of iOS, so an app can match on error.code on both platforms
            promise.reject(AGE_SIGNAL_ERROR_CODE, it.message, it)
        })
    }

    @ReactMethod
    override fun addListener(eventName: String) {
        listenersCount++

        when (eventName) {
            ON_GPP_SECTION_CHANGE_EVENT -> if (gppSectionChangeSubscription == null) {
                gppSectionChangeSubscription = UsercentricsEvent.onGppSectionChange { payload ->
                    emitEvent(ON_GPP_SECTION_CHANGE_EVENT, payload.serializeGppPayload())
                }
            }

            ON_CONSENT_UPDATED_EVENT -> if (consentUpdatedSubscription == null) {
                // The consents are serialized as getConsents does it
                consentUpdatedSubscription = UsercentricsEvent.onConsentUpdated { payload ->
                    emitEvent(ON_CONSENT_UPDATED_EVENT, payload.consents.toWritableArray())
                }
            }
        }
    }

    @ReactMethod
    override fun removeListeners(count: Double) {
        listenersCount = (listenersCount - count.toInt()).coerceAtLeast(0)
        if (listenersCount == 0) {
            disposeSubscriptions()
        }
    }

    override fun invalidate() {
        disposeSubscriptions()
        listenersCount = 0
        super.invalidate()
    }

    private fun disposeSubscriptions() {
        gppSectionChangeSubscription?.dispose()
        gppSectionChangeSubscription = null
        consentUpdatedSubscription?.dispose()
        consentUpdatedSubscription = null
    }

    private fun emitEvent(eventName: String, payload: Any?) {
        reactApplicationContext.emitDeviceEvent(eventName, payload)
    }

    private fun readableMapValueToAny(map: ReadableMap): Any? {
        if (!map.hasKey("value")) return null
        return when (map.getType("value")) {
            ReadableType.Null -> null
            ReadableType.Boolean -> map.getBoolean("value")
            ReadableType.Number -> normalizeNumber(map.getDouble("value"))
            ReadableType.String -> map.getString("value")
            ReadableType.Map -> normalizeCompositeValue(map.getMap("value")?.toHashMap())
            ReadableType.Array -> normalizeCompositeValue(map.getArray("value")?.toArrayList())
        }
    }

    private fun normalizeCompositeValue(value: Any?): Any? {
        return when (value) {
            is Double -> normalizeNumber(value)
            is ArrayList<*> -> value.map { normalizeCompositeValue(it) }
            is HashMap<*, *> -> value.entries.associate { (key, nestedValue) ->
                key.toString() to normalizeCompositeValue(nestedValue)
            }
            else -> value
        }
    }

    private fun normalizeNumber(value: Double): Any {
        return if (value % 1.0 == 0.0) value.toInt() else value
    }

    private fun runOnUiThread(block: () -> Unit) {
        UiThreadUtil.runOnUiThread(block)
    }

    companion object {
        const val NAME = "RNUsercentricsModule"
        const val ON_GPP_SECTION_CHANGE_EVENT = "onGppSectionChange"
        const val ON_CONSENT_UPDATED_EVENT = "onConsentUpdated"
        const val ON_LOGIN_CLICKED_EVENT = "onLoginClicked"
        const val ON_SUBSCRIBE_CLICKED_EVENT = "onSubscribeClicked"
        const val AGE_SIGNAL_ERROR_CODE = "usercentrics_reactNative_setAgeSignal_error"

        // Fixed text: it never repeats what the app sent
        const val INVALID_AGE_SIGNAL_REQUEST_MESSAGE = "Invalid age signal: the request is malformed"
    }
}
