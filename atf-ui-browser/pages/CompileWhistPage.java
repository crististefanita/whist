import org.teavm.backend.javascript.JSModuleType;
import org.teavm.tooling.ConsoleTeaVMToolLog;
import org.teavm.tooling.TeaVMProblemRenderer;
import org.teavm.tooling.TeaVMTool;

import java.io.File;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import ro.cardtable.ui.theme.TableColors;

class CompileWhistPage {
    public static void main(String[] args) throws Exception {
        var compiler = new TeaVMTool();
        compiler.setMainClass("ro.cardtable.browser.WhistPage");
        compiler.setTargetDirectory(new File(args[0]));
        compiler.setTargetFileName("whist-engine.mjs");
        compiler.setJsModuleType(JSModuleType.ES2015);
        compiler.setObfuscated(true);
        compiler.getTransformers().add("ro.cardtable.browser.BrowserUnicode");
        var log = new ConsoleTeaVMToolLog(false);
        compiler.setLog(log);
        compiler.generate();
        var problems = compiler.getProblemProvider();
        if (!problems.getProblems().isEmpty()) {
            TeaVMProblemRenderer.describeProblems(compiler.getDependencyInfo().getCallGraph(), problems, log);
        }
        if (compiler.wasCancelled() || !problems.getSevereProblems().isEmpty()) {
            throw new IllegalStateException("The Whist engine did not compile for browsers");
        }
        for (int size : new int[]{180, 192, 512}) writeIcon(new File(args[0]), size);
    }

    private static void writeIcon(File site, int size) throws Exception {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.scale(size, size);
            graphics.setColor(new Color(TableColors.TABLE_FELT));
            graphics.fill(new java.awt.geom.Rectangle2D.Double(0, 0, 1, 1));
            graphics.setColor(new Color(TableColors.ACTIVE_SEAT_STROKE));
            graphics.fill(new RoundRectangle2D.Double(.17, .11, .66, .78, .08, .08));
            graphics.setColor(new Color(TableColors.SURFACE));
            graphics.fill(new RoundRectangle2D.Double(.19, .13, .62, .74, .06, .06));
            var spade = new Path2D.Double();
            spade.moveTo(.5, .28);
            spade.curveTo(.45, .38, .31, .45, .31, .55);
            spade.curveTo(.31, .68, .47, .69, .5, .58);
            spade.curveTo(.53, .69, .69, .68, .69, .55);
            spade.curveTo(.69, .45, .55, .38, .5, .28);
            spade.closePath();
            graphics.setColor(new Color(TableColors.INK)); graphics.fill(spade);
            var stem = new Path2D.Double();
            stem.moveTo(.5, .54); stem.lineTo(.43, .73); stem.lineTo(.57, .73); stem.closePath();
            graphics.fill(stem);
        } finally { graphics.dispose(); }
        if (!ImageIO.write(image, "png", new File(site, "whist-icon-" + size + ".png")))
            throw new IllegalStateException("PNG icon encoder is unavailable");
    }
}
