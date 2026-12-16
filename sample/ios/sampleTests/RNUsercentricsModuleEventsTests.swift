import XCTest
import UsercentricsUI

@testable import react_native_usercentrics
@testable import Usercentrics

// RCTEventEmitter.sendEvent needs a bridge, which a unit test does not have: this module records the events instead of sending them
private final class RecordingModule: RNUsercentricsModule {

  var sentEvents: [(name: String, body: Any?)] = []

  override func sendEvent(withName name: String!, body: Any!) {
    sentEvents.append((name: name, body: body))
  }
}

class RNUsercentricsModuleEventsTests: XCTestCase {

  private var module: RecordingModule!
  private var fakeUsercentrics: FakeUsercentricsManager!

  override func setUp() {
    module = RecordingModule()
    fakeUsercentrics = FakeUsercentricsManager()
    module.queue = FakeDispatchQueue()
    module.usercentricsManager = fakeUsercentrics
  }

  override func tearDown() {
    fakeUsercentrics = nil
    module = nil
  }

  func testSupportedEventsHaveOnConsentUpdated() {
    let events = module.supportedEvents() ?? []

    XCTAssertTrue(events.contains("onConsentUpdated"))
    XCTAssertTrue(events.contains("onGppSectionChange"))
    XCTAssertTrue(events.contains("onLoginClicked"))
    XCTAssertTrue(events.contains("onSubscribeClicked"))
  }

  func testNothingIsSubscribedBeforeAListenerIsAdded() {
    XCTAssertEqual(0, fakeUsercentrics.onConsentUpdatedCalls)
    XCTAssertNil(fakeUsercentrics.consentUpdatedCallback)
  }

  func testStartObservingSubscribesToTheConsentUpdates() {
    module.startObserving()

    XCTAssertEqual(1, fakeUsercentrics.onConsentUpdatedCalls)
    XCTAssertNotNil(fakeUsercentrics.consentUpdatedCallback)
    XCTAssertNotNil(fakeUsercentrics.gppSectionChangeCallback)
  }

  func testStartObservingTwiceKeepsOneSubscription() {
    module.startObserving()
    module.startObserving()

    XCTAssertEqual(1, fakeUsercentrics.onConsentUpdatedCalls)
  }

  func testStopObservingThenStartObservingSubscribesAgain() {
    module.startObserving()
    module.stopObserving()
    module.startObserving()

    XCTAssertEqual(2, fakeUsercentrics.onConsentUpdatedCalls)
  }

  func testConsentUpdateIsSentAsOnConsentUpdatedWithTheConsents() {
    module.startObserving()

    fakeUsercentrics.consentUpdatedCallback?(UpdatedConsentPayload(consents: [.mock(), .mock()],
                                                                   controllerId: "controller-id",
                                                                   tcString: nil,
                                                                   uspString: nil,
                                                                   acString: nil))

    XCTAssertEqual(1, module.sentEvents.count)
    XCTAssertEqual("onConsentUpdated", module.sentEvents[0].name)
    guard let consents = module.sentEvents[0].body as? [NSDictionary] else {
      XCTFail("The body should be the list of consents")
      return
    }
    XCTAssertEqual(2, consents.count)
    XCTAssertEqual("AAAA", consents[0]["templateId"] as? String)
    XCTAssertEqual(true, consents[0]["status"] as? Bool)
    XCTAssertEqual(0, consents[0]["type"] as? Int)
    XCTAssertEqual("BBBB", consents[0]["dataProcessor"] as? String)
    XCTAssertEqual("1.2.3", consents[0]["version"] as? String)
    XCTAssertEqual(false, consents[0]["isEssential"] as? Bool)
    XCTAssertEqual("marketing", consents[0]["category"] as? String)
    XCTAssertEqual(false, consents[0]["isExempt"] as? Bool)
    XCTAssertEqual(1, (consents[0]["history"] as? [NSDictionary])?.count)
  }

  func testConsentUpdateHasTheShapeOfGetConsents() {
    let consents: [UsercentricsServiceConsent] = [.mock()]
    fakeUsercentrics.getConsentsResponse = consents
    var getConsentsResult: [NSDictionary]?
    module.getConsents({ result in
      getConsentsResult = result as? [NSDictionary]
    }, reject: { _, _, _ in
      XCTFail("Should not go here")
    })

    module.startObserving()
    fakeUsercentrics.consentUpdatedCallback?(UpdatedConsentPayload(consents: consents,
                                                                   controllerId: "controller-id",
                                                                   tcString: nil,
                                                                   uspString: nil,
                                                                   acString: nil))

    XCTAssertNotNil(getConsentsResult)
    XCTAssertEqual(getConsentsResult, module.sentEvents.first?.body as? [NSDictionary])
  }

  func testConsentUpdateCarriesOnlyTheConsents() {
    module.startObserving()

    fakeUsercentrics.consentUpdatedCallback?(UpdatedConsentPayload(consents: [.mock()],
                                                                   controllerId: "controller-id",
                                                                   tcString: "tc-string",
                                                                   uspString: "usp-string",
                                                                   acString: "ac-string"))

    let body = String(describing: module.sentEvents[0].body)
    XCTAssertEqual(1, (module.sentEvents[0].body as? [NSDictionary])?.count)
    XCTAssertFalse(body.contains("controller-id"))
    XCTAssertFalse(body.contains("tc-string"))
    XCTAssertFalse(body.contains("usp-string"))
    XCTAssertFalse(body.contains("ac-string"))
  }

  func testConsentUpdateWithoutConsentsIsSentAsAnEmptyList() {
    module.startObserving()

    fakeUsercentrics.consentUpdatedCallback?(UpdatedConsentPayload(consents: [],
                                                                   controllerId: "controller-id",
                                                                   tcString: nil,
                                                                   uspString: nil,
                                                                   acString: nil))

    XCTAssertEqual(0, (module.sentEvents[0].body as? [NSDictionary])?.count)
  }

  func testEveryConsentUpdateIsSent() {
    module.startObserving()
    let payload = UpdatedConsentPayload(consents: [.mock()], controllerId: "controller-id", tcString: nil, uspString: nil, acString: nil)

    fakeUsercentrics.consentUpdatedCallback?(payload)
    fakeUsercentrics.consentUpdatedCallback?(payload)

    XCTAssertEqual(["onConsentUpdated", "onConsentUpdated"], module.sentEvents.map { $0.name })
  }

  func testGppSectionChangeIsStillSentAsOnGppSectionChange() {
    module.startObserving()

    fakeUsercentrics.gppSectionChangeCallback?(GppSectionChangePayload(data: "section-data"))

    XCTAssertEqual(1, module.sentEvents.count)
    XCTAssertEqual("onGppSectionChange", module.sentEvents[0].name)
    XCTAssertEqual("section-data", (module.sentEvents[0].body as? NSDictionary)?["data"] as? String)
  }
}
