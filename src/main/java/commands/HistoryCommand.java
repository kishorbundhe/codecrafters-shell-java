package commands;

import static java.nio.file.Files.lines;
import static java.nio.file.Files.readAllBytes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.rmi.server.ExportException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import pipe.PipelineStage;
import pipe.PipelineUtils;

public class HistoryCommand implements Command {

  private static ArrayList<String> history = setHistory();

  private static final List<HistoryOptionSupport> OPTIONS =
      List.of(
          new HistoryRCommandSupport(),
          new HistoryWCommandSupport(),
          new HistoryACommandSupport(),
          new HistoryNCommandSupport());

  @Override
  public boolean execute(PipelineStage stage) {
    if (stage.getOptions() != null && !stage.getOptions().isEmpty()) {
      OPTIONS.forEach(option -> option.execute(stage, history));
      return true;
    }

    printEntries(stage, history, 0, history.size());
    return true;
  }

  private static void printEntries(
      PipelineStage stage, List<String> entries, int start, int count) {
    for (int i = 0; i < count; i++) {
      PipelineUtils.writeOutput(stage, (start + i + 1) + " " + entries.get(start + i), true);
    }
  }

  public static void add(String userInput) {
    if (!userInput.isEmpty()) {
      history.add(userInput.trim());
    }
  }

  public static void clearHistory() {
    history.clear();
  }

  public static ArrayList<String> getHistory() {
    return history;
  }

  public static ArrayList<String> setHistory() {
      ArrayList<String> history = new ArrayList<>();
      try {
          Path path = Path.of(System.getenv("HISTFILE"));
          boolean exists = Files.exists(path);
          if (exists) {
              List<String> strings = Files.readAllLines(path);
              history.addAll(strings);
          }
      } catch (Exception ex) {
          // ignore
      }
      return history;
  }

  private interface HistoryOptionSupport {
    boolean execute(PipelineStage stage, ArrayList<String> history);
  }

  private static final class HistoryNCommandSupport implements HistoryOptionSupport {

    @Override
    public boolean execute(PipelineStage stage, ArrayList<String> history) {
      try {
        int count = Integer.parseInt(stage.getOptions());
        if (!stage.getOptions().isEmpty() && count < history.size()) {
          printEntries(stage, history, history.size() - count, count);
        } else {
          printEntries(stage, history, 0, count);
        }
      } catch (NumberFormatException e) {
        return false;
      }
      return true;
    }
  }

  private static final class HistoryRCommandSupport implements HistoryOptionSupport {

    @Override
    public boolean execute(PipelineStage stage, ArrayList<String> history) {
      if (!stage.getOptions().contains("-r")) {
        return false;
      }

      String[] arguments = stage.getOptions().split(" ");
      try {
        lines(Path.of(arguments[1])).forEach(history::add);
      } catch (IOException e) {
        // Preserve history's existing behavior of ignoring file errors.
      }
      return true;
    }
  }

  private static final class HistoryWCommandSupport implements HistoryOptionSupport {

    @Override
    public boolean execute(PipelineStage stage, ArrayList<String> history) {
      if (!stage.getOptions().contains("-w")) {
        return false;
      }

      String[] arguments = stage.getOptions().split(" ");
      try {
        File file = Files.createFile(Path.of(arguments[1])).toFile();
        for (String entry : history) {
          Files.write(Path.of(file.getAbsolutePath()), entry.getBytes(), StandardOpenOption.APPEND);
          Files.write(
              Path.of(file.getAbsolutePath()),
              System.lineSeparator().getBytes(),
              StandardOpenOption.APPEND);
        }
      } catch (IOException e) {
        // Preserve history's existing behavior of ignoring file errors.
      }
      return true;
    }
  }

  private static final class HistoryACommandSupport implements HistoryOptionSupport {

    @Override
    public boolean execute(PipelineStage stage, ArrayList<String> history) {
      if (!stage.getOptions().contains("-a")) {
        return false;
      }

      String[] arguments = stage.getOptions().split(" ");
      Path path = Path.of(arguments[1]);
      try {
        File file = Files.exists(path) ? path.toFile() : Files.createFile(path).toFile();
        List<String> entriesToAppend = entriesSincePreviousAppend(history);
        for (String entry : entriesToAppend) {
          Files.write(Path.of(file.getAbsolutePath()), entry.getBytes(), StandardOpenOption.APPEND);
          Files.write(
              Path.of(file.getAbsolutePath()),
              System.lineSeparator().getBytes(),
              StandardOpenOption.APPEND);
        }
      } catch (IOException e) {
        System.out.println(e.fillInStackTrace().toString());
      }
      return false;
    }

    private static List<String> entriesSincePreviousAppend(ArrayList<String> history) {
      ArrayList<String> entries = new ArrayList<>();
      Iterator<String> iterator = history.reversed().iterator();
      int appendCommands = 0;
      while (iterator.hasNext()) {
        String entry = iterator.next();
        if (entry.contains("history -a")) {
          appendCommands++;
        }
        if (appendCommands >= 2) {
          break;
        }
        entries.add(entry);
      }
      return entries.reversed();
    }
  }
}
