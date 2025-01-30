package com.mattstine.lab.setup;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        HelloWorldTest.class
})
@IncludeTags({
        "FirstSubmissionTest"
})
public class FirstSubmissionSuite {
}
