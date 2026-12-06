package inputProcessor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputProcessorTest {

  @Test
  void parseCommandAndOptionsWithnoOptions() {
    String userInput = "ls";
    CommandParts commandParts = InputProcessor.parseCommandAndOptions(userInput);
    assertEquals("ls", commandParts.command());
    assertEquals(null, commandParts.options());
  }
//  @Test
//  void parse
@Test
void parseCommandAndOptionsWithEmptyOptions() {
    String userInput = "ls ";
    CommandParts commandParts = InputProcessor.parseCommandAndOptions(userInput);
    assertEquals("ls", commandParts.command());
    assertEquals("", commandParts.options());
}
}
