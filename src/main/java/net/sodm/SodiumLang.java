package net.sodm;

import net.sodm.util.Timer;
import net.sodm.util.Interpreter;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

public class SodiumLang {
    public static String WORK_DIRECTORY;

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

        Path path = Paths.get(target);
        File file = path.toFile();

        if (!file.exists()) {
            System.err.println("Cannot find file '" + target + "'");
            return;
        }

        WORK_DIRECTORY = file.getAbsoluteFile().getParentFile().getAbsolutePath();

        try {
            Interpreter.run(path);
        } catch (Exception throwable) {
            System.err.println(throwable.getMessage());
//            System.err.println(throwable.getClass().getName() + ": " + throwable.getMessage());
//            throw new RuntimeException(throwable);
        }

        timer.stop();
        Duration time = timer.getTime();
        String s = time.toMinutesPart() + "m " + time.toSecondsPart() + "s " + time.toMillisPart() + "ms";

        if (logTime)
            System.out.print("\n" + s);
    }
}