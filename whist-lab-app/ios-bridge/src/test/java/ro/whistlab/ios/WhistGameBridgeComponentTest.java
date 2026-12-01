package ro.whistlab.ios;

import org.junit.Test;
import ro.whistlab.app.bidding.HumanBidSelection;
import ro.whistlab.core.ai.policy.AiPolicy;
import ro.whistlab.core.config.AiDifficulty;
import ro.whistlab.core.config.GameConfig;
import ro.whistlab.core.rules.GameMode;
import ro.whistlab.core.session.GameSession;
import org.json.JSONArray;
import org.json.JSONObject;
import atf.gradle.audit.GradleAuditedTest;
import atf.gradle.audit.GradleInputs;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;
import static atf.gradle.audit.assertions.GradleAssertions.assertFalse;
import static atf.gradle.audit.assertions.GradleAssertions.assertTrue;

public final class WhistGameBridgeComponentTest extends GradleAuditedTest {
    private static final Pattern LEGAL_CARD = Pattern.compile(
            "\"legalCards\":\\[\\{\"suit\":\"([A-Z]+)\",\"rank\":(\\d+)");

    @Test
    public void publicStateKeepsOpponentHandsHiddenAndOffersOnlyHumanActions() {
        GradleInputs.fixture("Public state projection", "player count", 4,
                "variant", "ROMANIAN_WHIST", "difficulty", "NORMAL", "seed", 20261107L);
        JSONObject state = new JSONObject(GradleInputs.created("serialized game state", startGame()));
        JSONArray players = state.getJSONArray("players");

        assertEquals("BIDDING", state.getString("phase"));
        assertEquals(0, state.getInt("biddingSeat"));
        assertTrue(state.getJSONArray("allowedBids").length() > 0);
        assertEquals(state.getInt("handSize"), state.getJSONArray("hand").length());
        assertEquals(4, players.length());
        for (int index = 0; index < players.length(); index++) {
            assertFalse(players.getJSONObject(index).has("hand"));
        }
        assertFalse(state.has("cardBack"));
    }

    @Test
    public void checkpointRoundTripPreservesAnInProgressHumanTurn() {
        GradleInputs.fixture("Checkpoint round trip", "player count", 4,
                "variant", "ROMANIAN_WHIST", "seed", 20261107L);
        String initial = GradleInputs.created("initial bidding state", startGame());
        String bidding = WhistGameBridge.submitBid(0);
        GradleInputs.created("state after bidding", bidding);
        Matcher card = LEGAL_CARD.matcher(bidding);
        assertTrue(bidding, card.find());

        String afterPlay = WhistGameBridge.playCard(card.group(1), Integer.parseInt(card.group(2)));
        String checkpoint = WhistGameBridge.saveCheckpoint();
        GradleInputs.created("persisted checkpoint", checkpoint);
        String restored = WhistGameBridge.restoreGame(checkpoint);

        assertFalse(initial.isEmpty());
        assertFalse(checkpoint.isEmpty());
        assertEquals(afterPlay, restored);
    }

    @Test
    public void invalidCheckpointReturnsBridgeErrorInsteadOfThrowingAcrossObjectiveC() {
        GradleInputs.fixture("Invalid checkpoint", "checkpoint", "not-base64");
        JSONObject response = new JSONObject(WhistGameBridge.restoreGame("not-base64"));

        assertTrue(response.has("error"));
        assertTrue(WhistGameBridge.currentState().isEmpty());
    }

    @Test
    public void humanAdviceMatchesAndroidRegardlessOfOpponentDifficulty() throws Exception {
        JSONObject fixture = sharedFixture();
        GradleInputs.fixture("Shared Android/iOS cases", "original fixture", fixture.toString());
        assertEquals(1, fixture.getInt("schemaVersion"));
        JSONArray cases = fixture.getJSONArray("cases");
        assertEquals(2, cases.length());
        for (int index = 0; index < cases.length(); index++) {
            JSONObject scenario = cases.getJSONObject(index);
            AiDifficulty difficulty = AiDifficulty.valueOf(scenario.getString("difficulty"));
            GameSession reference = GameSession.newGame(GameConfig.newMatch(
                    fixture.getInt("playerCount"), GameMode.valueOf(fixture.getString("mode")), difficulty,
                    fixture.getLong("seed"), fixture.getBoolean("streakBonuses"),
                    fixture.getInt("streakPoints"), fixture.getBoolean("allowZeroGame")),
                    fixture.getString("humanName"));
            while (reference.snapshot().biddingSeat() != 0) {
                var state = reference.snapshot();
                reference.submitBid(state.biddingSeat(), AiPolicy.chooseBid(state, state.biddingSeat(), difficulty));
            }
            assertEquals(reference.snapshot(), ro.whistlab.app.persistence.GameCheckpointCodec
                    .fromJson(scenario.getString("checkpoint")).snapshot());
            var before = reference.snapshot();
            int expected = new HumanBidSelection().request(reference).orElseThrow().evaluate();
            JSONObject actual = new JSONObject(WhistGameBridge.startGame(
                    fixture.getInt("playerCount"), fixture.getString("mode"), difficulty.name(),
                    fixture.getString("humanName"), fixture.getBoolean("streakBonuses"),
                    fixture.getInt("streakPoints"), fixture.getBoolean("allowZeroGame"), fixture.getLong("seed")));
            GradleInputs.created(scenario.getString("id") + " / native bridge projection", actual.toString());
            assertEquals(scenario.getString("id"), expected, actual.getInt("recommendedBid"));
            assertEquals(scenario.getInt("expectedBid"), expected);
            assertEquals(before, reference.snapshot());
            assertTrue(actual.getJSONArray("players").getJSONObject(0).isNull("bid"));
        }
    }

    private static String startGame() {
        return WhistGameBridge.startGame(4, "ROMANIAN_WHIST", "NORMAL", "Cristi",
                true, 10, true, 20261107L);
    }

    @Test
    public void mountedInputFixtureRemainsLegalAndHasIndependentJvmScores() throws Exception {
        JSONObject fixture = sharedFixture();
        String checkpoint = fixture.getString("uiManualCheckpoint");
        GameSession game = ro.whistlab.app.persistence.GameCheckpointCodec.fromJson(checkpoint);
        GradleInputs.fixture("Mounted human-to-AI input", "checkpoint", checkpoint,
                "independent expected totals", fixture.getJSONArray("uiManualTotals").toString());
        assertEquals(4, game.snapshot().players().size());
        assertEquals(1, game.snapshot().handSize());
        assertEquals(0, game.snapshot().currentSeat());
        int accepted = 0;
        while (game.snapshot().phase() == ro.whistlab.core.session.GamePhase.PLAYING && accepted < 4) {
            var state = game.snapshot();
            game.playCard(state.currentSeat(), AiPolicy.chooseCard(state, state.currentSeat(), AiDifficulty.NORMAL));
            accepted++;
        }
        assertEquals(4, accepted);
        assertEquals(ro.whistlab.core.session.GamePhase.SCORE, game.snapshot().phase());
        var actual = game.snapshot().players().stream().map(player -> player.totalScore()).toList();
        GradleInputs.created("scores after one human card and three AI cards", actual.toString());
        assertEquals(fixture.getJSONArray("uiManualTotals").toList(), actual);
    }

    @Test
    public void longHandAdviceUsesTheSameNonMutatingAndroidOwner() throws Exception {
        JSONObject fixture = sharedFixture();
        GameSession game = ro.whistlab.app.persistence.GameCheckpointCodec.fromJson(fixture.getString("longHandCheckpoint"));
        var before = game.snapshot();
        GradleInputs.fixture("Long-hand Android/iOS advice", "checkpoint", fixture.getString("longHandCheckpoint"),
                "expected advice", fixture.getInt("expectedLongBid"));
        int advised = new HumanBidSelection().request(game).orElseThrow().evaluate();
        assertEquals(fixture.getInt("expectedLongBid"), advised);
        assertEquals(before, game.snapshot());
    }

    private static JSONObject sharedFixture() throws java.io.IOException {
        try (var input = java.util.Objects.requireNonNull(
                WhistGameBridgeComponentTest.class.getResourceAsStream("/android-ios-parity.json"), "Shared iOS parity fixture")) {
            return new JSONObject(new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
        }
    }
}
