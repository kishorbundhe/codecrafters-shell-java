package commands;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import pipe.PipelineStage;

public class ExitCommand implements Command {

  @Override
  public boolean execute(PipelineStage pipelineStage) {
    try {
      Path path = Path.of(System.getenv("HISTFILE"));
      boolean deleted = Files.deleteIfExists(path);

      Files.createFile(path);
      ArrayList<String> history = HistoryCommand.getHistory();
      Files.write(
          Path.of(path.toUri()), history, Charset.defaultCharset(), StandardOpenOption.APPEND);

    } catch (Exception ex) {
      // ignore
    }
    return false;
  }
}
