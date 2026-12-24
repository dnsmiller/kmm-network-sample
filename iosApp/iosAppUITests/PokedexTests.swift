import XCTest

final class PokedexTests: XCTestCase {
    private let app = XCUIApplication()

    override func setUpWithError() throws {
        continueAfterFailure = false
        XCUIDevice.shared.orientation = .portrait
    }

    func testMenu() {
        app.launch()
        XCTAssertTrue(app.buttons["client.Ktor"].waitForExistence(timeout: 30))
        XCTAssertTrue(app.buttons["client.Ktorfit"].isHittable)
        capture("Menu")
    }

    // Only the live tests depend on PokéAPI.
    func testLiveClients() {
        app.launch()
        for client in ["Ktor", "Ktorfit"] {
            let menu = app.buttons["client." + client]
            openClient(menu)
            let first = app.buttons["pokemon.1"]
            XCTAssertTrue(first.waitForExistence(timeout: 45))
            XCTAssertTrue(app.staticTexts[client].exists)
            XCTAssertTrue(first.label.contains("Bulbasaur"))
            capture(client + "-catalog")
            first.tap()
            let name = app.staticTexts["Bulbasaur"]
            XCTAssertTrue(name.waitForExistence(timeout: 45))
            XCTAssertTrue(app.staticTexts[client].exists)
            XCTAssertTrue(app.staticTexts["#001"].exists)
            capture(client + "-card")
            if client == "Ktor" {
                rotateCard(to: .landscapeLeft, name: name)
                capture("Landscape")
                rotateCard(to: .portrait, name: name)
                app.buttons["Back"].tap()
            } else {
                let start = app.coordinate(withNormalizedOffset: CGVector(dx: 0.025, dy: 0.52))
                start.press(forDuration: 0.1, thenDragTo: start.withOffset(CGVector(dx: 240, dy: 0)))
            }
            XCTAssertTrue(first.waitForExistence(timeout: 8))
            app.buttons["Back"].tap()
            XCTAssertTrue(menu.waitForExistence(timeout: 8))
        }
    }

    #if DEBUG && targetEnvironment(simulator)
    func testLiveRetry() {
        app.launchArguments = ["-OfflineOnce"]
        app.launch()
        openClient(app.buttons["client.Ktorfit"])
        XCTAssertTrue(app.staticTexts["No internet connection."].waitForExistence(timeout: 30))
        capture("Offline")
        app.buttons["Try again"].tap()
        XCTAssertTrue(app.buttons["pokemon.1"].waitForExistence(timeout: 45))
        XCTAssertFalse(app.buttons["Try again"].exists)
    }
    #endif

    private func openClient(_ button: XCUIElement) {
        XCTAssertTrue(button.waitForExistence(timeout: 30))
        XCTAssertTrue(button.isHittable)
        button.tap()
        // A busy simulator can drop the first input during launch.
        if !button.waitForNonExistence(timeout: 5), button.isHittable {
            button.tap()
        }
        XCTAssertTrue(button.waitForNonExistence(timeout: 10))
    }

    private func rotateCard(to orientation: UIDeviceOrientation, name: XCUIElement) {
        XCUIDevice.shared.orientation = orientation
        // Device orientation changes before the SwiftUI layout has settled.
        let layout = NSPredicate { [self] _, _ in
            let frame = app.windows.firstMatch.frame
            guard name.isHittable, !frame.isEmpty else { return false }
            return orientation.isLandscape
                ? frame.width > frame.height && name.frame.midX > frame.midX
                : frame.height > frame.width && name.frame.minY > frame.midY
        }
        let ready = XCTNSPredicateExpectation(predicate: layout, object: name)
        wait(for: [ready], timeout: 15)
    }

    private func capture(_ name: String) {
        let image = XCTAttachment(screenshot: XCUIScreen.main.screenshot())
        image.name = name
        image.lifetime = .keepAlways
        add(image)
    }
}
