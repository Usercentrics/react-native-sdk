package com.usercentrics.reactnative

import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.JavaOnlyArray
import com.facebook.react.bridge.JavaOnlyMap
import com.facebook.react.bridge.ReactApplicationContext
import com.usercentrics.reactnative.api.UsercentricsProxy
import com.usercentrics.reactnativemodule.fake.FakePromise
import com.usercentrics.sdk.UpdatedConsentPayload
import com.usercentrics.sdk.UsercentricsConsentHistoryEntry
import com.usercentrics.sdk.UsercentricsDisposableEvent
import com.usercentrics.sdk.UsercentricsEvent
import com.usercentrics.sdk.UsercentricsSDK
import com.usercentrics.sdk.UsercentricsServiceConsent
import com.usercentrics.sdk.models.settings.UsercentricsConsentType
import com.usercentrics.sdk.services.gpp.GppSectionChangePayload
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RNUsercentricsModuleEventsTest {

    private val context = mockk<ReactApplicationContext>(relaxed = true)
    private val sdk = mockk<UsercentricsSDK>()
    private val proxy = mockk<UsercentricsProxy> { every { instance } returns sdk }
    private val module = RNUsercentricsModule(context, proxy, mockk())

    private val consentUpdatedEvent = mockk<UsercentricsDisposableEvent<UpdatedConsentPayload>>(relaxed = true)
    private val gppSectionChangeEvent = mockk<UsercentricsDisposableEvent<GppSectionChangePayload>>(relaxed = true)
    private val consentUpdatedCallback = slot<(UpdatedConsentPayload) -> Unit>()
    private val gppSectionChangeCallback = slot<(GppSectionChangePayload) -> Unit>()

    private val consents = listOf(
        UsercentricsServiceConsent(
            templateId = "ocv9HNX_g",
            status = true,
            history = listOf(
                UsercentricsConsentHistoryEntry(status = false, type = UsercentricsConsentType.IMPLICIT, timestampInMillis = 1000L),
                UsercentricsConsentHistoryEntry(status = true, type = UsercentricsConsentType.EXPLICIT, timestampInMillis = 2000L),
            ),
            type = UsercentricsConsentType.EXPLICIT,
            dataProcessor = "Facebook SDK",
            version = "1.2.3",
            isEssential = false,
            category = "marketing",
            isExempt = false,
        ),
        UsercentricsServiceConsent(
            templateId = "BJz7qNsdj-7",
            status = false,
            history = emptyList(),
            type = null,
            dataProcessor = "Usercentrics Consent Management Platform",
            version = "2.0.0",
            isEssential = true,
            category = "essential",
            isExempt = true,
        ),
    )

    @Before
    fun setUp() {
        // Arguments.createMap() and createArray() build native objects, which need the React Native libraries: a JVM test uses the Java ones
        mockkStatic(Arguments::class)
        every { Arguments.createMap() } answers { JavaOnlyMap() }
        every { Arguments.createArray() } answers { JavaOnlyArray() }

        mockkObject(UsercentricsEvent)
        every { UsercentricsEvent.onConsentUpdated(capture(consentUpdatedCallback)) } returns consentUpdatedEvent
        every { UsercentricsEvent.onGppSectionChange(capture(gppSectionChangeCallback)) } returns gppSectionChangeEvent
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    // What the SDK reports to the JavaScript listener of the event
    private fun emittedBy(eventName: String): Any {
        val body = slot<Any>()
        verify(exactly = 1) { context.emitDeviceEvent(eventName, capture(body)) }
        return body.captured
    }

    @Test
    fun `addListener of onConsentUpdated subscribes to the consent updates of the SDK`() {
        module.addListener("onConsentUpdated")

        verify(exactly = 1) { UsercentricsEvent.onConsentUpdated(any()) }
        verify(exactly = 0) { UsercentricsEvent.onGppSectionChange(any()) }
    }

    @Test
    fun `a second listener of onConsentUpdated shares the subscription to the SDK`() {
        module.addListener("onConsentUpdated")
        module.addListener("onConsentUpdated")

        verify(exactly = 1) { UsercentricsEvent.onConsentUpdated(any()) }
    }

    @Test
    fun `a consent update is emitted as onConsentUpdated with the consents in the shape getConsents answers`() {
        every { sdk.getConsents() } returns consents
        val getConsentsPromise = FakePromise()
        module.getConsents(getConsentsPromise)
        module.addListener("onConsentUpdated")

        consentUpdatedCallback.captured.invoke(UpdatedConsentPayload(consents = consents, controllerId = "controller-id"))

        val emitted = emittedBy("onConsentUpdated") as JavaOnlyArray
        assertEquals(getConsentsPromise.resolveValue, emitted)
        assertEquals(2, emitted.size())
        val first = emitted.getMap(0)!!
        assertEquals("ocv9HNX_g", first.getString("templateId"))
        assertEquals(true, first.getBoolean("status"))
        assertEquals(UsercentricsConsentType.EXPLICIT.ordinal, first.getInt("type"))
        assertEquals("Facebook SDK", first.getString("dataProcessor"))
        assertEquals("1.2.3", first.getString("version"))
        assertEquals(false, first.getBoolean("isEssential"))
        assertEquals("marketing", first.getString("category"))
        assertEquals(false, first.getBoolean("isExempt"))
        assertEquals(2, first.getArray("history")!!.size())
        // A service without a type has no type, as in getConsents
        assertTrue(!emitted.getMap(1)!!.hasKey("type"))
        assertEquals(true, emitted.getMap(1)!!.getBoolean("isExempt"))
    }

    @Test
    fun `a consent update carries only the consents, not the rest of the payload of the SDK`() {
        module.addListener("onConsentUpdated")

        consentUpdatedCallback.captured.invoke(
            UpdatedConsentPayload(
                consents = consents,
                controllerId = "controller-id",
                tcString = "tc-string",
                uspString = "usp-string",
                acString = "ac-string",
            )
        )

        val emitted = emittedBy("onConsentUpdated") as JavaOnlyArray
        assertEquals(consents.size, emitted.size())
        assertTrue(!emitted.toString().contains("controller-id"))
        assertTrue(!emitted.toString().contains("tc-string"))
    }

    @Test
    fun `a consent update without consents is emitted as an empty list`() {
        module.addListener("onConsentUpdated")

        consentUpdatedCallback.captured.invoke(UpdatedConsentPayload(consents = emptyList(), controllerId = "controller-id"))

        assertEquals(0, (emittedBy("onConsentUpdated") as JavaOnlyArray).size())
    }

    @Test
    fun `addListener of the other events does not subscribe to the consent updates`() {
        module.addListener("onLoginClicked")
        module.addListener("onSubscribeClicked")
        module.addListener("somethingElse")

        verify(exactly = 0) { UsercentricsEvent.onConsentUpdated(any()) }
        verify(exactly = 0) { UsercentricsEvent.onGppSectionChange(any()) }
    }

    @Test
    fun `removeListeners disposes the subscription when the last listener is removed`() {
        module.addListener("onConsentUpdated")
        module.addListener("onConsentUpdated")

        module.removeListeners(1.0)
        verify(exactly = 0) { consentUpdatedEvent.dispose() }

        module.removeListeners(1.0)
        verify(exactly = 1) { consentUpdatedEvent.dispose() }
    }

    @Test
    fun `removeListeners of more listeners than were added disposes the subscription without failing`() {
        module.addListener("onConsentUpdated")

        module.removeListeners(5.0)

        verify(exactly = 1) { consentUpdatedEvent.dispose() }
    }

    @Test
    fun `the SDK is subscribed again when a listener is added after all of them were removed`() {
        module.addListener("onConsentUpdated")
        module.removeListeners(1.0)

        module.addListener("onConsentUpdated")

        verify(exactly = 2) { UsercentricsEvent.onConsentUpdated(any()) }
        verify(exactly = 1) { consentUpdatedEvent.dispose() }
    }

    @Test
    fun `removing the listener of another event keeps the consent updates coming`() {
        // React Native tells removeListeners how many listeners went away but not which ones
        module.addListener("onConsentUpdated")
        module.addListener("onGppSectionChange")

        module.removeListeners(1.0)

        verify(exactly = 0) { consentUpdatedEvent.dispose() }
        verify(exactly = 0) { gppSectionChangeEvent.dispose() }

        module.removeListeners(1.0)

        verify(exactly = 1) { consentUpdatedEvent.dispose() }
        verify(exactly = 1) { gppSectionChangeEvent.dispose() }
    }

    @Test
    fun `removing a login or subscribe listener does not dispose the subscriptions of the other events`() {
        module.addListener("onGppSectionChange")
        module.addListener("onConsentUpdated")
        module.addListener("onLoginClicked")
        module.addListener("onSubscribeClicked")

        module.removeListeners(2.0)

        verify(exactly = 0) { gppSectionChangeEvent.dispose() }
        verify(exactly = 0) { consentUpdatedEvent.dispose() }
    }

    @Test
    fun `invalidate disposes the subscriptions and forgets the listeners`() {
        module.addListener("onConsentUpdated")
        module.addListener("onGppSectionChange")

        module.invalidate()

        verify(exactly = 1) { consentUpdatedEvent.dispose() }
        verify(exactly = 1) { gppSectionChangeEvent.dispose() }

        // The count restarted: one new listener subscribes again, and removing it disposes again
        module.addListener("onConsentUpdated")
        module.removeListeners(1.0)
        verify(exactly = 2) { UsercentricsEvent.onConsentUpdated(any()) }
        verify(exactly = 2) { consentUpdatedEvent.dispose() }
    }

    @Test
    fun `a section change of GPP is still emitted as onGppSectionChange`() {
        module.addListener("onGppSectionChange")

        gppSectionChangeCallback.captured.invoke(GppSectionChangePayload("section-data"))

        verify(exactly = 1) { UsercentricsEvent.onGppSectionChange(any()) }
        verify(exactly = 0) { UsercentricsEvent.onConsentUpdated(any()) }
        val emitted = emittedBy("onGppSectionChange") as JavaOnlyMap
        assertEquals("section-data", emitted.getString("data"))
    }
}
