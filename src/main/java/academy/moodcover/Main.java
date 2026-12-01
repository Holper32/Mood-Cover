package academy.moodcover;

import academy.moodcover.cli.RenderCommand;
import picocli.CommandLine;

/** Точка входа в MoodCover. */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        int exitCode = new CommandLine(new RenderCommand()).execute(args);
        System.exit(exitCode);
    }
}
