package commands;

import pipe.PipelineStage;
import pipe.PipelineUtils;

public class PwdCommand implements Command {

    @Override
    public boolean execute(PipelineStage pipelineStage) {
        PipelineUtils.writeOutput(pipelineStage,System.getProperty("user.dir"));
        return true;
    }
}
