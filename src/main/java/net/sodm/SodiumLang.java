package net.sodm;

import net.sodm.util.Timer;
import net.sodm.util.build.BuildParser;
import net.sodm.util.build.Interpreter;
import net.sodm.util.build.OptionSet;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;

public class SodiumLang {
    private static final String BUILD_FILE_NAME = "sodm.build";

    static void main(String[] args) {
        Timer timer = new Timer();
        timer.start();
        if (args.length == 0) {
            System.err.println("Cannot find path");
            return;
        }
        if (args.length != 2) {
            System.err.println("Illegal arguments count: 2 required");
            return;
        }

        String target = args[0];
        String logTimeArg = args[1];

        boolean logTime = false;
        if (logTimeArg.equals("true"))
            logTime = true;
        else if (!logTimeArg.equals("false")) {
            System.err.format("Illegal second argument: true/false required, %s found\n", logTimeArg);
            return;
        }

        Path path = Path.of(target);
        File file = path.toFile();

        if (!file.exists()) {
            System.err.println("Cannot find file '" + target + "'");
            return;
        }

        Interpreter interpreter;
        if (file.isDirectory()) {
            String s = target + "/" + BUILD_FILE_NAME;
            File buildFile = new File(s);
            if (!buildFile.exists()) {
                System.err.println("Cannot find file '" + s + "'");
            }
            BuildParser parser = new BuildParser(buildFile);
            // todo
            OptionSet ops = parser.parse();
            interpreter = Interpreter.fromOps(ops);
        } else {
            interpreter = Interpreter.fromSingle(path);
        }

        try {
            interpreter.run();
        } catch (Throwable throwable) {
            System.err.println(throwable.getClass().getName() + ": " + throwable.getMessage());
//            throw new RuntimeException(throwable);
        }

        timer.stop();
        Duration time = timer.getTime();
        String s = time.toMinutesPart() + "m " + time.toSecondsPart() + "s " + time.toMillisPart() + "ms";

        if (logTime)
            System.out.print("\n" + s);
    }
}