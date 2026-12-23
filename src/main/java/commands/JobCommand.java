package commands;

import pipe.PipelineStage;

public class JobCommand implements Command{
    @Override
    public boolean execute(PipelineStage pipelineStage) {
        return true;
    }
}
