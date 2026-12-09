package lineReader;

import inputProcessor.InputProcessor;
import commands.ValidCommand;
import inputProcessor.CommandParts;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.jline.builtins.Completers;
import org.jline.keymap.KeyMap;
import org.jline.reader.*;
import org.jline.reader.impl.completer.StringsCompleter;
import org.jline.reader.impl.history.DefaultHistory;
import org.jline.terminal.Terminal;

import static org.jline.reader.LineReader.*;

public class CustomLineReader {

  public static LineReader configureLineReader(Terminal terminal) {
    Collection<String> dynamicStrings = getCurrentCommands();
    Completer dynamicCompleter = new StringsCompleter(dynamicStrings);
    Completer fileNameCompleter = new Completers.FileNameCompleter();
    // Completer aggregateCompleter = new AggregateCompleter(dynamicCompleter,
    // fileNameCompleter);

    AtomicInteger tabCount = new AtomicInteger(0);
    History history = new DefaultHistory();
    LineReader lineReader = LineReaderBuilder.builder()
        .terminal(terminal)
        .parser(new DisableEscapingChars())
        .completer(dynamicCompleter)
        .history(history)
        .variable(BELL_STYLE, "audible")
        .variable(TAB_WIDTH, 2)
        .option(LineReader.Option.AUTO_LIST, true) // Automatically list options+
        .option(LineReader.Option.LIST_PACKED, true) // Display completions in a compact form
        .option(LineReader.Option.AUTO_MENU, false) // Show menu automatically
        .option(LineReader.Option.MENU_COMPLETE, true) // Cycle through completions
        .build();

    Widget customTabWidget = getTabWidget(terminal, lineReader, dynamicCompleter, fileNameCompleter, tabCount);
    lineReader.getWidgets().put("customtab-widget", customTabWidget);
    KeyMap<Binding> keyMap = lineReader.getKeyMaps().get(LineReader.MAIN);
    keyMap.bind(customTabWidget, "\t");
    return lineReader;
  }

  private static Widget getTabWidget(
      Terminal terminal,
      LineReader lineReader,
      Completer dynamicCompleter,
      Completer fileNameCompleter,
      AtomicInteger tabCount) {
    return () -> {
      String input = lineReader.getBuffer().toString();
      CommandParts commandParts = InputProcessor.parseCommandAndOptions(input);
      List<String> matches =
          findCompletionsMatches(lineReader, dynamicCompleter, fileNameCompleter, commandParts, input);

      if (isCommandCompletion(commandParts)) {
        // handle command completion after matches are found
        handleCommandCompletions(terminal, lineReader, matches, tabCount);
      } else if (!matches.isEmpty()) {
        // handle file completion
        if (matches.getFirst().endsWith("/"))
          // is a directory
          replaceBuffer(lineReader, commandParts.command() + " " + matches.getFirst());
        else replaceBuffer(lineReader, commandParts.command() + " " + matches.getFirst() + " ");
      } else {
          // file completion with no matches
          lineReader.callWidget(BEEP);
      }
      return true;
    };
  }

  private static boolean isCommandCompletion(CommandParts parts) {
      return Objects.isNull(parts.options());
  // input contains something like "ls "
  }

  private static List<String> findCompletionsMatches(
      LineReader reader,
      Completer commandCompleter,
      Completer fileCompleter,
      CommandParts commandParts,
      String input) {
    List<Candidate> candidates = new ArrayList<>();
    if (!isCommandCompletion(commandParts)) {
      try {
        // file completer
        ParsedLine parsed = getParsedLine(reader, commandParts.options());
        fileCompleter.complete(reader, parsed, candidates);
      } catch (SyntaxError ignored) {
        return List.of();
      }
      return getMatchedCandidates(candidates, commandParts.options());
    }
    // command completer
    ParsedLine parsed = reader.getParsedLine();
    if (parsed == null) {
      try {
        parsed = getParsedLine(reader, input);
      } catch (SyntaxError ignored) {
        return List.of();
      }
    }
    commandCompleter.complete(reader, parsed, candidates);
    return getMatchedCandidates(candidates, input);
  }

  private static ParsedLine getParsedLine(LineReader reader, String input) {
    return reader.getParser().parse(input, input.length(), Parser.ParseContext.COMPLETE);
  }

  private static void handleCommandCompletions(
      Terminal terminal, LineReader reader, List<String> matches, AtomicInteger tabCount) {
    if (matches.isEmpty()) {
      reader.callWidget(BEEP);
    } else if (matches.size() == 1) {
      reader.callWidget(EXPAND_OR_COMPLETE);
    } else if (tabCount.get() == 0) {
      if (matches.getLast().contains(matches.getFirst())) {
        replaceBuffer(reader, matches.getFirst());
      } else {
        reader.callWidget(BEEP);
        tabCount.incrementAndGet();
      }
    } else {
      terminal.writer().println();
      matches.forEach(match -> terminal.writer().print(match + "  "));
      terminal.writer().println();
      terminal.flush();
      reader.callWidget(REDRAW_LINE);
      reader.callWidget(REDISPLAY);
      tabCount.set(0);
    }
  }

  private static void replaceBuffer(LineReader reader, String value) {
    reader.getBuffer().clear();
    reader.getBuffer().write(value);
    reader.callWidget(REDRAW_LINE);
    reader.getTerminal().flush();
  }

  private static List<String> getMatchedCandidates(
      List<Candidate> candidates, String wordUserHastyped) {
    List<String> matchedCandidates;
    Set<String> uniqueCandidates = candidates.stream().sorted().map(Candidate::value).collect(Collectors.toSet());
    matchedCandidates = uniqueCandidates.stream()
        .sorted()
        .filter(candidate -> candidate.toLowerCase().startsWith(wordUserHastyped.toLowerCase()))
        .toList();
    return matchedCandidates;
  }

  private static Collection<String> getCurrentCommands() {
    String path = System.getenv("PATH");
    String[] directories = path.split(File.pathSeparator);
    List<String> commandsFromPath = new ArrayList<>();

    for (String dir : directories) {
      // list all files in the directory and check if the command exists
      Path dirPath = Paths.get(dir);
      boolean isDirectory = Files.isDirectory(dirPath);
      if (isDirectory) {
        try {
          List<String> temp = Files.list(dirPath)
              .filter(Files::isExecutable)
              .map(file -> file.getFileName().toString())
              .toList();
          commandsFromPath.addAll(temp);

        } catch (IOException e) {

          e.printStackTrace();
        }
      }
    }
    List<String> defaultCommands = new ArrayList<>();
    for (ValidCommand values : ValidCommand.values()) {
      defaultCommands.add(values.getCommand());
    }

    defaultCommands.addAll(commandsFromPath);
    Collections.sort(defaultCommands);
    return defaultCommands;
  }
}
