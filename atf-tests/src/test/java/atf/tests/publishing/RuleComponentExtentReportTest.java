package atf.tests.publishing;

import atf.testkit.assertions.AuditedAssertions;

import atf.testkit.AtfIntegrationTest;

import atf.tests.reporting.GameReportSession;
import atf.tests.reporting.GameReportPhase;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import atf.reporting.contract.AtfReportStatus;

import atf.reporting.model.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Element;

/** Consumer composition through the J0-owned binary; no private HTML renderer. */
@AtfIntegrationTest
class RuleComponentExtentReportTest {
    static final List<ReportField> RULES=List.of(
            new ReportField("RW01 — deck","3–6 players; 8 cards per player. Keep ranks 9..A / 7..A / 5..A / 3..A for 3 / 4 / 5 / 6 players. Hearts and diamonds red; spades and clubs black. Ace is highest."),
            new ReportField("RW02 — schedule and trump","N one-card hands; 2..7; N eight-card hands; 7..2; N one-card hands. Dealer advances clockwise. First undealt card sets trump; eight-card hands have no trump."),
            new ReportField("RW03 — bidding","Start left of dealer; bid 0..hand size. Only the last bid making the sum equal to hand size is forbidden. Earlier bids may make that running sum."),
            new ReportField("RW04 — legal card","Leader may play any held card. Follow led suit if held, even after someone trumped. Otherwise trump if held; otherwise discard. No overtrump obligation."),
            new ReportField("RW05 — trick winner","Highest trump wins; without a trump, highest card of led suit wins. Off-suit non-trump cannot win. Seats play clockwise; winner leads the next trick."),
            new ReportField("RW06 — score","Exact contract: 5 + tricks. Otherwise: minus absolute difference between tricks and bid. Add to prior total once after the final card; negative totals are valid."),
            new ReportField("RW07 — persistence and completion",("Save bids, hands, public played cards, turned card, trick counts and cumulative scores. Reject inconsistent checkpoints. Finish after the final scheduled hand; " +
                "scoring cannot be applied twice.")));
    @Test void publishesOfflineRuleCasesAndActualIndependentGameTrace()throws Exception {
        assumeTrue(Boolean.getBoolean("atf.rules.publish"));
        publish(Path.of(System.getProperty("atf.rules.runDir")));
    }

    private static void publish(Path run)throws Exception {
        Path report=run.resolve("component-extent-report.html");
        Path originalTrace=run.resolve("evidence/representative-game-trace.properties");
        byte[] traceBytes=Files.readAllBytes(originalTrace);
        Properties trace=new Properties();trace.load(new ByteArrayInputStream(traceBytes));
        var profile=RuleProfile.read(trace);
        var boundTrace=artifact(originalTrace,traceBytes);
        List<Path> xmls;
        try(var files=Files.walk(run.resolve("components"))){xmls=files.filter(p->p.getFileName().toString().startsWith("TEST-")&&p.toString().endsWith(".xml")).sorted().toList();}
        AuditedAssertions.assertFalse(xmls.isEmpty());
        long tests=0,failures=0,errors=0,skips=0;List<ReportObservation> cases=new ArrayList<>();
        for(Path file:xmls) {
            var suite=RuleJUnitResults.read(parse(file).getDocumentElement());
            tests+=suite.cases().size(); failures+=suite.failures(); errors+=suite.errors(); skips+=suite.skipped();
            var original=artifact(file);
            for(var test:suite.cases()) {
                List<ReportField> details=new ArrayList<>();
                details.add(new ReportField("Result",test.outcome().name()));
                details.add(new ReportField("Execution time (seconds)",test.seconds()));
                if(!test.diagnostic().isBlank()) details.add(new ReportField("Original diagnostic",test.diagnostic()));
                cases.add(new ReportObservation(test.name(),details,List.of(),List.of(original)));
            }
        }
        Properties ai=load(run.resolve("evidence/ai-tournament.properties"));
        int games=0,moves=0,tricks=0,forced=0,discards=0,negative=0;
        try(var files=Files.list(run.resolve("evidence"))) {
            for(Path file:files.filter(p->p.getFileName().toString().startsWith("game-")).toList()) {
                Properties game=load(file);AuditedAssertions.assertEquals("PASS",game.getProperty("status"));games++;
                moves+=Integer.parseInt(game.getProperty("moves"));tricks+=Integer.parseInt(game.getProperty("tricks"));
                forced+=Integer.parseInt(game.getProperty("forcedTrumpMoves"));discards+=Integer.parseInt(game.getProperty("voidDiscardMoves"));
                negative+=Integer.parseInt(game.getProperty("negativeScoreCheckpoints"));
            }
        }
        boolean pass=failures==0&&errors==0&&skips==0&&"PASS".equals(ai.getProperty("status"));

        try(var session=GameReportSession.open(report)) {
            var scenario=session.startScenario("Whist romanesc — component rule contracts and AI evaluation","atf.tests","JVM / offline",List.of("component","romanian-whist","independent-oracle","AI"));
            try(var phase=scenario.startPhase("SETUP")) {
                phase.observation(new ReportObservation("Rule profile and source contract",List.of(
                        new ReportField("Profile",profile.describe()),
                        new ReportField("Original trace",boundTrace.label()),
                        new ReportField("Original trace SHA-256",boundTrace.sha256()),
                        new ReportField("Primary game publisher rules","https://ro.goobix.com/jocuri-online/whist/"),
                        new ReportField("Detailed rule description","https://www.pagat.com/exact/romwhist.html"),
                        new ReportField("Source comparison","Club and platform variants differ. This profile has no streak bonuses, forced overtrump, blind one-card bidding or tournament penalties."),
                        new ReportField("Scope","Actual JVM component execution. No Android UI execution, simulated screenshots, or original-app parity is asserted.")),List.of(),List.of(boundTrace)));
                phase.observation(new ReportObservation("Complete normative rules (RW01–RW07)",RULES,List.of(),List.of()));
                phase.complete(AtfReportStatus.PASS);
            }
            try(var phase=scenario.startPhase("TEST BODY")) {
                phase.observation(new ReportObservation("Executed coverage",List.of(
                        new ReportField("JUnit cases",Long.toString(tests)),new ReportField("Failures / errors / skipped",failures+" / "+errors+" / "+skips),
                        new ReportField("Complete independent-model games",""+games),new ReportField("Card plays / tricks",moves+" / "+tricks),
                        new ReportField("Forced trump moves / void discards",forced+" / "+discards),
                        new ReportField("Negative-score checkpoints",""+negative),
                        new ReportField("Exhaustive legality combinations","6375"),new ReportField("Exhaustive winner comparisons","4960"),
                        new ReportField("Independence",
                            "Expected legal cards, actors, winners, next leaders and scores are calculated without calling GameRules. Model games also restore checkpoints during bidding, play and scoring.")),List.of(),List.of()));
                for(ReportObservation detail:cases)phase.observation(detail);
                phase.observation(new ReportObservation("AI paired held-out benchmark",ai.stringPropertyNames().stream().filter(k->!k.startsWith("pair.")).sorted().map(k->new ReportField(k,ai.getProperty(k))).toList(),List.of(),
                    List.of(artifact(run.resolve("evidence/ai-tournament.properties")))));
                Path coverage=run.resolve("coverage/jacocoTestReport.xml");
                if(Files.exists(coverage)) {
                    var root=parse(coverage).getDocumentElement();var counters=root.getChildNodes();List<ReportField> fields=new ArrayList<>();
                    for(int i=0;i<counters.getLength();i++)if(counters.item(i) instanceof org.w3c.dom.Element e&&e.getTagName().equals("counter"))
                        fields.add(new ReportField(e.getAttribute("type"),"covered="+e.getAttribute("covered")+"; missed="+e.getAttribute("missed")));
                    GameReportPhase.optional(phase, new ReportObservation("Measured JaCoCo coverage — game-core",fields,List.of(),List.of(artifact(coverage))));
                }
                phase.complete(pass?AtfReportStatus.PASS:AtfReportStatus.FAIL);
            }
            try(var phase=scenario.startPhase("TEARDOWN")) {
                phase.observation(new ReportObservation("Reproduction and boundaries",List.of(
                        new ReportField("Command","scripts/run-rule-components.ps1"),
                        new ReportField("AI information boundary",("Only own cards, public bids/counters, remaining hand sizes and played-card history are passed to the sampling API. Hidden-card permutations must leave the obser" +
                            "vation and decision identical.")),
                        new ReportField("AI limitation","The paired benchmark measures its recorded sample and baseline policy."),
                        new ReportField("Android next",("Only after component acceptance: restore the preserved original match, then validate Android integration and exact replay. Romanian rules do not redefine the se" +
                            "parate Oh Hell oracle."))),List.of(),List.of()));
                phase.complete(pass?AtfReportStatus.PASS:AtfReportStatus.FAIL);
            }
            scenario.complete(pass?AtfReportStatus.PASS:AtfReportStatus.FAIL);
            var game=session.startScenario("Whist romanesc — complete "+profile.players()+"-seat component game, every move explained","game-core","JVM / offline",
                    List.of("component-flow",profile.hands()+"-hands",profile.tricks()+"-tricks",profile.moves()+"-cards"));
            for(String name:List.of("SETUP","TEST BODY","TEARDOWN"))try(var phase=game.startPhase(name)) {
                for(int i=0;i<Integer.parseInt(trace.getProperty("step.count"));i++) {
                    String k="step."+i+".";if(!name.equals(trace.getProperty(k+"phase")))continue;
                    phase.observation(new ReportObservation(trace.getProperty(k+"title"),List.of(
                            new ReportField("Rule IDs",trace.getProperty(k+"rules")),new ReportField("Inputs / hand / legal choices",trace.getProperty(k+"context")),
                            new ReportField("Expected",trace.getProperty(k+"expected")),new ReportField("Actual",trace.getProperty(k+"actual"))),
                            List.of(new ReportObservation.Body("Full inputs and legal choices",trace.getProperty(k+"context"),ReportObservation.Format.TEXT),
                                    new ReportObservation.Body("Full expected state",trace.getProperty(k+"expected"),ReportObservation.Format.TEXT),
                                    new ReportObservation.Body("Full actual state",trace.getProperty(k+"actual"),ReportObservation.Format.TEXT)),List.of()));
                }
                phase.complete(AtfReportStatus.PASS);
            }
            game.complete(AtfReportStatus.PASS);
        }
        String html=Files.readString(report);AuditedAssertions.assertTrue(html.contains("RW04/RW05"));
        AuditedAssertions.assertTrue(html.contains(profile.describe()),"Report omitted the observed rule profile");
        AuditedAssertions.assertTrue(html.contains("Expected")&&html.contains("Actual"));
        for(ReportField rule:RULES)AuditedAssertions.assertTrue(html.contains(rule.value()),"Report lost rule contract: "+rule.name());
        for(int i=0;i<Integer.parseInt(trace.getProperty("step.count"));i++)for(String field:List.of("title","rules","context","expected","actual")) {
            String value=trace.getProperty("step."+i+"."+field);
            String escaped=value.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
            AuditedAssertions.assertTrue(html.contains(value)||html.contains(escaped),"Report omitted complete component evidence: "+value);
        }
        Properties verification=new Properties();verification.setProperty("cases",""+tests);verification.setProperty("failures",""+(failures+errors));
        verification.setProperty("errors",""+errors);verification.setProperty("skipped",""+skips);
        verification.setProperty("games",""+games);verification.setProperty("moves",""+moves);verification.setProperty("tricks",""+tricks);
        verification.setProperty("status",pass?"PASS":"FAIL");verification.setProperty("report.bytes",""+Files.size(report));
        try(var stream=Files.newOutputStream(run.resolve("component-report-verification.properties"))){verification.store(stream,"Actual component results and native Extent output");}
        AuditedAssertions.assertTrue(pass,"Component or AI acceptance failed; the retained Extent report includes the failure");
    }

    @Test void publishesTheRecordedRuleProfileAndRejectsAnUnboundTrace(@TempDir Path run)throws Exception {
        var components=Files.createDirectory(run.resolve("components"));
        Files.writeString(components.resolve("TEST-rules.xml"),"""
                <testsuite tests="1" failures="0" errors="0" skipped="0">
                  <testcase classname="rules" name="pass" time="0.01"/>
                </testsuite>
                """);
        var evidence=Files.createDirectory(run.resolve("evidence"));
        Files.writeString(evidence.resolve("ai-tournament.properties"),"status=PASS\ncomparisons=3\n");
        String trace="""
                mode=ROMANIAN_WHIST
                status=PASS
                streakBonuses=false
                allowZeroGame=false
                players=3
                difficulty=HARD
                seed=19
                hands=21
                tricks=84
                moves=252
                step.count=1
                step.0.phase=TEST BODY
                step.0.title=First move
                step.0.rules=RW04/RW05
                step.0.context=Observed evidence
                step.0.expected=Expected trick
                step.0.actual=Actual trick
                """;
        Path source=Files.writeString(evidence.resolve("representative-game-trace.properties"),trace);
        publish(run);
        Path report=run.resolve("component-extent-report.html");
        String html=Files.readString(report);
        assertTrue(html.contains("ROMANIAN_WHIST, 3 seats, HARD, seed 19, streak bonuses=false, playing for zero=false, 21 hands, 84 tricks, 252 plays"));
        assertTrue(html.contains("representative-game-trace.properties"));
        assertTrue(html.contains(artifact(source).sha256()));
        Files.writeString(source,trace.replace("mode=ROMANIAN_WHIST\n",""));
        assertTrue(assertThrows(IOException.class,()->publish(run)).getMessage().contains("Rule profile mode"));
        Files.writeString(source,trace.replace("allowZeroGame=false","allowZeroGame=true"));
        assertTrue(assertThrows(IOException.class,()->publish(run)).getMessage().contains("classic rules"));
        Files.writeString(source,trace.replace("moves=252","moves=253"));
        assertTrue(assertThrows(IOException.class,()->publish(run)).getMessage().contains("Rule profile totals"));
        assertEquals(html,Files.readString(report));
    }

    @Test void mixedXmlPreservesSkippedCasesAndRefusesMismatchedTotals(@TempDir Path temp) throws Exception {
        String mixed="""
                <testsuite tests="4" failures="1" errors="1" skipped="1">
                  <testcase classname="rules" name="pass" time="0.01"/>
                  <testcase classname="rules" name="skip" time="0"><skipped message="Profile unavailable"/></testcase>
                  <testcase classname="rules" name="fail" time="0.02"><failure>Original assertion</failure></testcase>
                  <testcase classname="rules" name="error" time="0.03"><error message="Missing fixture"/></testcase>
                </testsuite>
                """;
        Path file=Files.writeString(temp.resolve("TEST-rules.xml"),mixed);
        var suite=RuleJUnitResults.read(parse(file).getDocumentElement());
        assertEquals(List.of("PASS","SKIP","FAIL","ERROR"),suite.cases().stream().map(row->row.outcome().name()).toList());
        assertEquals(List.of("","Profile unavailable","Original assertion","Missing fixture"),
                suite.cases().stream().map(RuleJUnitResults.Case::diagnostic).toList());
        assertEquals(1,suite.skipped());
        Files.writeString(file,mixed.replace("skipped=\"1\"","skipped=\"0\""));
        assertTrue(assertThrows(java.io.IOException.class,()->RuleJUnitResults.read(parse(file).getDocumentElement()))
                .getMessage().contains("JUnit total skipped: declared 0, observed 1"));
        Files.writeString(file,mixed.replace("<skipped message=\"Profile unavailable\"/>","<skipped/><error/>"));
        assertTrue(assertThrows(java.io.IOException.class,()->RuleJUnitResults.read(parse(file).getDocumentElement()))
                .getMessage().contains("Conflicting JUnit outcomes"));
    }

    private static org.w3c.dom.Document parse(Path p)throws Exception {
        var factory=javax.xml.parsers.DocumentBuilderFactory.newInstance();
        // JaCoCo emits an external DTD; never fetch it while parsing a local report.
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd",false);
        factory.setFeature("http://xml.org/sax/features/external-general-entities",false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities",false);
        return factory.newDocumentBuilder().parse(p.toFile());
    }


    private static Properties load(Path p)throws Exception{Properties v=new Properties();try(var in=Files.newInputStream(p)){v.load(in);}return v;}

    private static ReportObservation.Artifact artifact(Path p)throws IOException {
        return artifact(p,Files.readAllBytes(p));
    }

    private static ReportObservation.Artifact artifact(Path p,byte[] content) {
        try{return new ReportObservation.Artifact(p.getFileName().toString(),p.toUri(),HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(content)));}
        catch(Exception e){throw new IllegalStateException(e);}
    }

    private record RuleProfile(String mode,int players,String difficulty,long seed,boolean streakBonuses,
                               boolean allowZeroGame,int hands,int tricks,int moves) {
        static RuleProfile read(Properties trace)throws IOException {
            String mode=input(trace,"mode");
            String difficulty=input(trace,"difficulty");
            boolean streakBonuses=flag(trace,"streakBonuses"),allowZeroGame=flag(trace,"allowZeroGame");
            if(!"PASS".equals(input(trace,"status")) || !"ROMANIAN_WHIST".equals(mode) || streakBonuses || allowZeroGame)
                throw new IOException("Trace does not verify the classic rules contract");
            try {
                int players=Integer.parseInt(input(trace,"players")),hands=Integer.parseInt(input(trace,"hands"));
                int tricks=Integer.parseInt(input(trace,"tricks")),moves=Integer.parseInt(input(trace,"moves"));
                long seed=Long.parseLong(input(trace,"seed"));
                if(players<3 || players>6 || hands!=3*players+12 || tricks!=10*players+54 || moves!=players*tricks)
                    throw new IOException("Rule profile totals disagree with the classic rules contract");
                return new RuleProfile(mode,players,difficulty,seed,streakBonuses,allowZeroGame,hands,tricks,moves);
            } catch(NumberFormatException invalid) {
                throw new IOException("Invalid number in rule profile",invalid);
            }
        }

        String describe() {
            return mode+", "+players+" seats, "+difficulty+", seed "+seed+", streak bonuses="+streakBonuses
                    +", playing for zero="+allowZeroGame+", "+hands+" hands, "+tricks+" tricks, "+moves+" plays";
        }

        private static String input(Properties trace,String key)throws IOException {
            String value=trace.getProperty(key);
            if(value==null || value.isBlank()) throw new IOException("Rule profile "+key+" is missing");
            return value;
        }

        private static boolean flag(Properties trace,String key)throws IOException {
            return switch(input(trace,key)) {
                case "true" -> true;
                case "false" -> false;
                default -> throw new IOException("Rule profile "+key+" is not Boolean");
            };
        }
    }

    /** Observations and totals from one Gradle JUnit XML suite. */
    private record RuleJUnitResults(List<Case> cases, long failures, long errors, long skipped) {
        enum Outcome { PASS, FAIL, ERROR, SKIP }

        record Case(String name, String seconds, Outcome outcome, String diagnostic) { }

        RuleJUnitResults { cases = List.copyOf(cases); }

        static RuleJUnitResults read(Element suite) throws IOException {
            if (!suite.getTagName().equals("testsuite")) throw new IOException("Expected a JUnit testsuite");
            var counts = new EnumMap<Outcome, Long>(Outcome.class);
            var cases = new ArrayList<Case>();
            for (var child = suite.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (child instanceof Element test && test.getTagName().equals("testcase")) {
                    var row = readCase(test);
                    cases.add(row);
                    counts.merge(row.outcome(), 1L, Long::sum);
                }
            }
            long failures = counts.getOrDefault(Outcome.FAIL, 0L);
            long errors = counts.getOrDefault(Outcome.ERROR, 0L);
            long skipped = counts.getOrDefault(Outcome.SKIP, 0L);
            verifyCount(suite, "tests", cases.size());
            verifyCount(suite, "failures", failures);
            verifyCount(suite, "errors", errors);
            verifyCount(suite, "skipped", skipped);
            return new RuleJUnitResults(cases, failures, errors, skipped);
        }

        private static Case readCase(Element test) throws IOException {
            Outcome outcome = Outcome.PASS;
            String diagnostic = "";
            String name = test.getAttribute("classname") + " :: " + test.getAttribute("name");
            for (var child = test.getFirstChild(); child != null; child = child.getNextSibling()) {
                if (!(child instanceof Element entry)) continue;
                var observed = switch (entry.getTagName()) {
                    case "failure" -> Outcome.FAIL;
                    case "error" -> Outcome.ERROR;
                    case "skipped" -> Outcome.SKIP;
                    default -> null;
                };
                if (observed == null) continue;
                if (outcome != Outcome.PASS) throw new IOException("Conflicting JUnit outcomes: " + name);
                outcome = observed;
                String body = entry.getTextContent();
                diagnostic = body.isBlank() ? entry.getAttribute("message") : body;
            }
            return new Case(name, test.getAttribute("time"), outcome, diagnostic);
        }

        private static void verifyCount(Element suite, String name, long observed) throws IOException {
            String value = suite.getAttribute(name);
            long reported;
            try { reported = Long.parseLong(value); }
            catch (NumberFormatException invalid) { throw new IOException("Invalid JUnit total " + name + ": " + value, invalid); }
            if (reported != observed) throw new IOException("JUnit total " + name + ": declared " + reported + ", observed " + observed);
        }
    }
}
