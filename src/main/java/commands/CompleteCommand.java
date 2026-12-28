package commands;

import pipe.PipelineStage;

public class CompleteCommand implements Command{

    @Override
    public boolean execute(PipelineStage pipelineStage) {
        return true;
    }
}
