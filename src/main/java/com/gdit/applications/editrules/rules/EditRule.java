package com.gdit.applications.editrules.rules;

import java.util.List;

import com.gdit.applications.editrules.domain.ApplicationData;
import com.gdit.applications.editrules.domain.Violation;

public interface EditRule {

	String code();

	List<Violation> evaluate(ApplicationData application);

}
