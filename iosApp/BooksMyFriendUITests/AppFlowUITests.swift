import XCTest

@MainActor
final class AppFlowUITests: XCTestCase {
    private let app = XCUIApplication()

    override func setUp() async throws {
        continueAfterFailure = false
        app.launchArguments = ["-resetState"]
        app.launch()
    }

    func testReadsABookFromWelcomeToFinished() {
        XCTAssertTrue(app.textFields["name"].waitForExistence(timeout: 20))
        capture("1-welcome")
        app.textFields["name"].tap()
        app.textFields["name"].typeText("Mina\n")

        XCTAssertTrue(app.buttons["hero-read"].waitForExistence(timeout: 10))
        capture("2-home")

        app.tabBars.buttons["Explore"].tap()
        XCTAssertTrue(app.textFields["search"].waitForExistence(timeout: 5))
        capture("3-explore")
        app.textFields["search"].tap()
        app.textFields["search"].typeText("treasure\n")
        app.buttons["Treasure Island by Robert Louis Stevenson"].tap()

        XCTAssertTrue(app.buttons["save"].waitForExistence(timeout: 5))
        app.buttons["save"].tap()
        capture("4-detail")
        app.buttons["read"].tap()

        XCTAssertTrue(app.buttons["reader-settings"].waitForExistence(timeout: 5))
        capture("5-reader")
        app.buttons["reader-settings"].tap()
        XCTAssertTrue(app.buttons["Sepia"].waitForExistence(timeout: 5))
        app.buttons["Sepia"].tap()
        capture("6-reader-settings")
        app.coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.3)).tap()
        XCTAssertTrue(app.buttons["Sepia"].waitForNonExistence(timeout: 5))

        let finish = app.buttons["finish"]
        for _ in 0..<20 where !(finish.exists && finish.isHittable) {
            app.swipeLeft()
        }
        XCTAssertTrue(finish.isHittable)
        finish.tap()

        XCTAssertTrue(app.buttons["Read again"].waitForExistence(timeout: 5))
        app.buttons["detail-back"].tap()

        app.tabBars.buttons["Library"].tap()
        app.buttons["Saved"].tap()
        XCTAssertTrue(app.buttons["Treasure Island by Robert Louis Stevenson"].waitForExistence(timeout: 5))
        capture("7-library")

        app.tabBars.buttons["You"].tap()
        XCTAssertTrue(app.buttons["বাংলা"].waitForExistence(timeout: 5))
        capture("8-you")
        app.buttons["বাংলা"].tap()
        app.tabBars.buttons["হোম"].tap()
        capture("9-home-bangla")
    }

    private func capture(_ name: String) {
        let attachment = XCTAttachment(screenshot: app.screenshot())
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
    }
}
