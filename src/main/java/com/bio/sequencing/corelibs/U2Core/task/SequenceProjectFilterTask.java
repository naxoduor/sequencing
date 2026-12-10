package com.bio.sequencing.corelibs.U2Core.task;

import com.bio.sequencing.corelibs.U2Core.models.DNASequence;
import com.bio.sequencing.corelibs.U2Core.models.Document;
import com.bio.sequencing.corelibs.U2Core.models.GObject;
import com.bio.sequencing.corelibs.U2Core.models.Project;

import java.util.ArrayList;
import java.util.List;

public class SequenceProjectFilterTask
        extends AbstractProjectFilterTask<GObject> {

    public SequenceProjectFilterTask(Project project) {
        super(project);
    }

    @Override
    protected List<GObject> getProjectObjects() {

        List<GObject> result = new ArrayList<>();

        for (Document document : project.getDocuments()) {
            result.addAll(document.getObjects());
        }

        return result;
    }

    @Override
    protected boolean filterAccepts(GObject object) {
        return object instanceof DNASequence;
    }

    @Override
    protected void onFinished() {
        System.out.println(
                "Found " + getFilteredObjects().size()
                        + " sequence objects"
        );
    }
}