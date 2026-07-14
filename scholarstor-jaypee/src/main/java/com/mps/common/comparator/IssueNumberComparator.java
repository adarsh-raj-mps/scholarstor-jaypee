package com.mps.common.comparator;

import java.util.Comparator;

import com.mps.journal.model.Issue;

public class IssueNumberComparator implements Comparator<Issue> {

	@Override
	public int compare(Issue o1, Issue o2) {
		Issue s1 = (Issue) o1;
		Issue s2 = (Issue) o2;

		try {
			String num1 = s1.getNumber();
			if (num1.split("-").length > 1) {
				num1 = s1.getNumber().split("-")[0];
			}
			String num2 = s2.getNumber();
			if (num2.split("-").length > 1) {
				num2 = s2.getNumber().split("-")[0];
			}

			return Integer.valueOf(num2).compareTo(Integer.valueOf(num1));
		} catch (Exception e) {
			return s2.getNumber().compareTo(s1.getNumber());
		}
	}
}
