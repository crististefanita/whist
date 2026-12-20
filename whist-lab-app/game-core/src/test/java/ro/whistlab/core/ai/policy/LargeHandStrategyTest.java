package ro.whistlab.core.ai.policy;
import ro.whistlab.core.testing.match.PlayerObservations;

import ro.whistlab.core.ai.engine.MonteCarloAi;
import ro.whistlab.core.ai.engine.OneCardBidBelief;
import ro.whistlab.core.ai.engine.inference.BidConditioning;
import ro.whistlab.core.ai.simulation.PossibleDeals;
import ro.whistlab.core.config.AiDifficulty;
import ro.whistlab.core.config.GameConfig;
import ro.whistlab.core.testing.match.OfflineMatchHarness;
import ro.whistlab.core.learning.regression.RolloutPolicyRegressionTest;
import ro.whistlab.core.learning.tournament.AiTrainingTournamentTest;
import ro.whistlab.core.model.Card;
import ro.whistlab.core.model.PlayedCard;
import ro.whistlab.core.model.Trump;
import ro.whistlab.core.rules.GameMode;
import ro.whistlab.core.rules.GameRules;
import ro.whistlab.core.session.GamePhase;
import ro.whistlab.core.session.GameSession;
import static atf.gradle.audit.assertions.GradleAssertions.*;import java.util.*;import org.junit.Test;import ro.whistlab.core.baseline.v4.RoundFourAiPolicy;import ro.whistlab.core.baseline.v6.RoundSixMonteCarloAi;import ro.whistlab.coach.IndependentPlayer;
/** Strategy contracts follow the declared objective; frozen point-only policies remain explicit references. */
public class LargeHandStrategyTest extends atf.gradle.audit.GradleAuditedTest {
    private static final int FORCED_CARD_SAMPLES = 32;

 @Test public void oneCardBidsMaximizeExactChanceUnderTheSamePublicBidPrefix(){
  int changed=0;for(int seed=91;seed<111;seed++){var game=GameSession.newGame(atf.gradle.audit.GradleInputs.created("Game configuration before creation", new GameConfig(4,GameMode.ROMANIAN_WHIST,AiDifficulty.EXPERT,seed,true,10)));
   while(game.snapshot().phase()==GamePhase.BIDDING){var s=game.snapshot();int seat=s.biddingSeat();var view=MonteCarloAi.observe(s,seat);double chance=OneCardBidBelief.probability(view);var legal=GameRules.allowedBids(1,s.bidTotal(),s.bidsSubmitted()==3);
    int expected=legal.size()==1?legal.get(0):Math.abs(2*chance-1)<1e-12?1:chance>.5?1:0;
    int old=RoundFourAiPolicy.chooseBid(s,seat,AiDifficulty.EXPERT),actual=AiPolicy.chooseBid(s,seat,AiDifficulty.EXPERT);

    atf.gradle.audit.GradleInputs.fixture("Fixture before first assertion", "actual", actual, "chance", chance, "changed", changed, "expected", expected, "game", game, "legal", legal, "old", old, "s", s, "seat", seat, "seed", seed, "view", view);
    assertEquals("One-card contract follows posterior exact chance, not the old point threshold",expected,actual);assertEquals("Independent keeps its separately accepted V8 policy",ro.whistlab.coach.baseline.v8.RoundEightIndependentPlayer.bid(OfflineMatchHarness.roundEight(s,seat)).value(),IndependentPlayer.bid(PlayerObservations.independent(s,seat)).value());if(old!=actual)changed++;game.submitBid(seat,old);
   }
  }assertTrue("The intended objective change must be exercised by this retained prefix set",changed>0);
 }

 private static Card c(String code){return RolloutPolicyRegressionTest.card(code);}

 private static GameSession frame(int which){
  List<List<Card>> deal=switch(which){
   case 0 ->List.of(RolloutPolicyRegressionTest.hand("KH","AS"),RolloutPolicyRegressionTest.hand("AH","7S"),RolloutPolicyRegressionTest.hand("7H","AC"),RolloutPolicyRegressionTest.hand("7D","7C"));
   case 1 ->List.of(RolloutPolicyRegressionTest.hand("AH","7H"),RolloutPolicyRegressionTest.hand("KH","8H"),RolloutPolicyRegressionTest.hand("QH","9H"),RolloutPolicyRegressionTest.hand("JH","10H"));
   default->List.of(RolloutPolicyRegressionTest.hand("7H","AH"),RolloutPolicyRegressionTest.hand("10H","7C"),RolloutPolicyRegressionTest.hand("JH","7D"),RolloutPolicyRegressionTest.hand("QH","7S"));};
  var game=GameSession.fromDeal(new GameConfig(4,GameMode.ROMANIAN_WHIST,AiDifficulty.EXPERT,813+which,true,10),deal,which==0?Trump.SPADES:Trump.NO_TRUMP,which==2?0:3);
  while(game.snapshot().phase()==GamePhase.BIDDING){var s=game.snapshot();game.submitBid(s.biddingSeat(),which==1&&s.biddingSeat()==0?1:0);}if(which==2){game.playCard(1,c("10H"));game.playCard(2,c("JH"));game.playCard(3,c("QH"));}return game;
 }

    @Test public void safetyRankingDoesNotRelabelPointEvidenceAsProbability() {
        int compared = 0;
        for (int which = 0; which < 3; which++) {
            var view = MonteCarloAi.observe(frame(which).snapshot(), 0);
            var current = MonteCarloAi.chooseCard(view);
            var neutral = withoutFirstOpposingZeroBid(view);
            var unconditioned = MonteCarloAi.chooseCard(neutral);
            var frozen = (RoundSixMonteCarloAi.View) RolloutPolicyRegressionTest.frozenView(neutral);
            var reference = RoundSixMonteCarloAi.chooseCard(frozen);
            atf.gradle.audit.GradleInputs.fixture("RoundSix and current decisions on the same incomplete public bid prefix",
                    "frame", which, "public view", view, "neutral view", neutral, "reference", reference,
                    "neutral decision", unconditioned, "conditioned decision", current);
            assertEquals("The incomplete prefix contributes no bid weights", 0, BidConditioning.evidenceCount(neutral));
            assertEquals("RoundSix and the current neutral model cover the same candidate count",
                    reference.candidates().size(), unconditioned.candidates().size());
            var neutralCards = unconditioned.candidates().stream().map(MonteCarloAi.Candidate::card).toList();
            var conditionedCards = current.candidates().stream().map(MonteCarloAi.Candidate::card).toList();
            assertEquals("Bid evidence preserves candidate coverage", neutralCards, conditionedCards);
            for (var candidate : unconditioned.candidates()) {
                double expected = reference.candidates().stream().filter(c -> c.card().equals(candidate.card()))
                        .findFirst().orElseThrow().meanContractPoints();
                assertEquals("Neutral point estimates agree with frozen RoundSix", expected, candidate.meanContractPoints(), 1e-10);
                compared++;
            }
            var led = view.trick().isEmpty() ? null : view.trick().get(0).card().suit();
            var legal = GameRules.legalCards(view.hand(), led, view.trump(), view.mode());
            assertTrue("Both ranking paths select a legal card",
                    legal.contains(current.card()) && legal.contains(unconditioned.card()));
        }
        assertTrue("RoundSix parity covers at least six candidate scores", compared >= 6);
    }

    @Test public void conditionedContractPointsMatchForcedContinuationScores() {
        var fixture = forcedContinuation();
        for (var candidate : fixture.decision().candidates()) {
            var expected = fixture.expectation(candidate.card());
            atf.gradle.audit.GradleInputs.fixture("Forced continuations give the weighted score of each card",
                    "public view", fixture.view(), "candidate", candidate, "expected points", expected.points(),
                    "uniform points", expected.uniformPoints());
            assertEquals("The conditioned candidates use the declared sampled budget", FORCED_CARD_SAMPLES, candidate.samples());
            assertEquals("Conditioned point evidence is the normalized weighted score", expected.points(), candidate.meanContractPoints(), 1e-10);
            assertTrue("This fixture detects uniform weighting of contract points",
                    Math.abs(expected.points() - expected.uniformPoints()) > 1e-10);
        }
    }

    @Test public void conditionedExactFrequencyCountsOnlyCompletedContracts() {
        var fixture = forcedContinuation();
        boolean distinguishesUniformFrequency = false;
        for (var candidate : fixture.decision().candidates()) {
            var expected = fixture.expectation(candidate.card());
            atf.gradle.audit.GradleInputs.fixture("Forced continuations yield separate exact-contract evidence",
                    "public view", fixture.view(), "candidate", candidate, "exact frequency", expected.exactFrequency(),
                    "uniform frequency", expected.uniformFrequency());
            assertEquals("Exact-contract frequency counts normalized weight only where the bid is met",
                    expected.exactFrequency(), candidate.exactContractProbability(), 1e-10);
            assertTrue("Point totals and exact-contract frequency differ for these candidates",
                    Math.abs(expected.points() - expected.exactFrequency()) > 1e-10);
            distinguishesUniformFrequency |= Math.abs(expected.exactFrequency() - expected.uniformFrequency()) > 1e-10;
        }
        assertTrue("At least one candidate detects uniform weighting of exact contracts", distinguishesUniformFrequency);
    }

    private static MonteCarloAi.View withoutFirstOpposingZeroBid(MonteCarloAi.View view) {
        var seats = new ArrayList<>(view.seats());
        int firstOpponent = (view.dealer() + 1) % seats.size();
        if (firstOpponent == view.seat()) firstOpponent = (firstOpponent + 1) % seats.size();
        var opponent = seats.get(firstOpponent);
        // A missing public bid ends the eligible prefix. Both evaluators still use target zero here.
        if (!Integer.valueOf(0).equals(opponent.bid())) throw new IllegalStateException("Fixture must retain a zero target");
        seats.set(firstOpponent, new MonteCarloAi.Seat(opponent.remaining(), null, opponent.won(), opponent.total(), opponent.streak()));
        return new MonteCarloAi.View(view.mode(), view.trump(), view.seat(), view.dealer(), view.handSize(), view.hand(),
                seats, view.trick(), view.history(), view.turnedCard(), view.streakBonuses(), view.streakBonusPoints(),
                view.streakPenaltyPoints());
    }

    private static ForcedContinuation forcedContinuation() {
        var view = MonteCarloAi.observe(frame(2).snapshot(), 0);
        var decision = MonteCarloAi.chooseCard(view);
        // After the actor plays last to the first trick, every player has exactly one forced card left.
        if (view.trick().size() != 3 || decision.candidates().size() != 2
                || !view.seats().stream().allMatch(s -> s.won() == 0 && s.streak() == 0 && Integer.valueOf(0).equals(s.bid()))) {
            throw new IllegalStateException("Expected two choices on the first trick with zero bids and no series bonus");
        }
        var worlds = new ArrayList<List<List<Card>>>();
        for (int sample = 0; sample < FORCED_CARD_SAMPLES; sample++) {
            worlds.add(PossibleDeals.sample(view, new Random(MonteCarloAi.seed(view, sample))));
        }
        var weights = worlds.stream().mapToDouble(world -> BidConditioning.likelihood(view, world)).toArray();
        return new ForcedContinuation(view, decision, worlds, weights, Arrays.stream(weights).sum());
    }

    private record ForcedExpectation(double points, double uniformPoints, double exactFrequency, double uniformFrequency) { }

    private record ForcedContinuation(MonteCarloAi.View view, MonteCarloAi.Decision decision,
                                      List<List<List<Card>>> worlds, double[] weights, double weightTotal) {
        ForcedExpectation expectation(Card first) {
            double weightedPoints = 0;
            double exactWeight = 0;
            int rawPoints = 0;
            int rawExact = 0;
            for (int i = 0; i < worlds.size(); i++) {
                int won = forcedTricksWon(view, worlds.get(i), first);
                // In Romanian Whist with bid zero and a neutral streak, zero tricks earns 5 points.
                int points = won == 0 ? 5 : -won;
                weightedPoints += points * weights[i];
                rawPoints += points;
                if (won == 0) {
                    exactWeight += weights[i];
                    rawExact++;
                }
            }
            return new ForcedExpectation(weightedPoints / weightTotal, rawPoints / (double) worlds.size(),
                    exactWeight / weightTotal, rawExact / (double) worlds.size());
        }
    }

    private static int forcedTricksWon(MonteCarloAi.View view, List<List<Card>> world, Card first) {
        var openingTrick = new ArrayList<>(view.trick());
        int actor = view.seat();
        openingTrick.add(new PlayedCard(actor, first));
        int openingWinner = GameRules.winningSeat(openingTrick, view.trump());
        var finalTrick = new ArrayList<PlayedCard>();
        for (int offset = 0; offset < world.size(); offset++) {
            int seat = (openingWinner + offset) % world.size();
            var hand = world.get(seat);
            var card = seat == actor ? hand.stream().filter(c -> !c.equals(first)).findFirst().orElseThrow() : hand.get(0);
            finalTrick.add(new PlayedCard(seat, card));
        }
        int finalWinner = GameRules.winningSeat(finalTrick, view.trump());
        return (openingWinner == actor ? 1 : 0) + (finalWinner == actor ? 1 : 0);
    }
}
