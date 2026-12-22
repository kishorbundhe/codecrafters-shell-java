package lineReader;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.jline.reader.LineReader;

interface Completion {
  void complete(LineReader reader, String command, List<String> matches, AtomicInteger tabCount);
}

final class FileCompletion implements Completion {

  @Override
  public void complete(
      LineReader reader, String command, List<String> matches, AtomicInteger tabCount) {
    if (matches.isEmpty()) {
        callBeep(reader);
        return;
    }
    if (matches.size() >= 2 && tabCount.get()==0) {
      tabCount.incrementAndGet();
        callBeep(reader);
        return;
    } else if(matches.size()>=2 && tabCount.get()==1){
        reader.getTerminal().writer().println();
        matches.forEach(match -> reader.getTerminal().writer().print(match + "  "));
        reader.getTerminal().writer().println();
        reader.getTerminal().flush();
        reader.callWidget(LineReader.REDRAW_LINE);
        reader.callWidget(LineReader.REDISPLAY);
        tabCount.set(0);
        return;
    }

    String match = matches.getFirst();
    String suffix = match.endsWith("/") ? "" : " ";
    replaceBuffer(reader, command + " " + match + suffix);
  }

    private static void callBeep(LineReader reader) {
        reader.callWidget(LineReader.BEEP);
    }

    private static void replaceBuffer(LineReader reader, String value) {
    reader.getBuffer().clear();
    reader.getBuffer().write(value);
    reader.callWidget(LineReader.REDRAW_LINE);
    reader.getTerminal().flush();
  }
}

final class CommandCompletion implements Completion {

  @Override
  public void complete(
      LineReader reader, String command, List<String> matches, AtomicInteger tabCount) {
    if (matches.isEmpty()) {
        callBeep(reader);
    } else if (matches.size() == 1) {
      reader.callWidget(LineReader.EXPAND_OR_COMPLETE);
    } else if (tabCount.get() == 0) {
      if (matches.getLast().contains(matches.getFirst())) {
        replaceBuffer(reader, matches.getFirst());
      } else {
          callBeep(reader);
          tabCount.incrementAndGet();
      }
    } else {
      reader.getTerminal().writer().println();
      matches.forEach(match -> reader.getTerminal().writer().print(match + "  "));
      reader.getTerminal().writer().println();
      reader.getTerminal().flush();
      reader.callWidget(LineReader.REDRAW_LINE);
      reader.callWidget(LineReader.REDISPLAY);
      tabCount.set(0);
    }
  }

    private static void callBeep(LineReader reader) {
        reader.callWidget(LineReader.BEEP);
    }

    private static void replaceBuffer(LineReader reader, String value) {
    reader.getBuffer().clear();
    reader.getBuffer().write(value);
    reader.callWidget(LineReader.REDRAW_LINE);
    reader.getTerminal().flush();
  }
}
