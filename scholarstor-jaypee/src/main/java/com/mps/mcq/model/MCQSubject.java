package com.mps.mcq.model;

import com.mps.common.model.Subject;

public class MCQSubject extends Subject {
	private static final long serialVersionUID = 8483465797511383676L;

	private Long mcqId;
	private Integer count;

	public Long getMcqId() {
		return mcqId;
	}

	public void setMcqId(Long mcqId) {
		this.mcqId = mcqId;
	}

	public Integer getCount() {
		return count;
	}

	public void setCount(Integer count) {
		this.count = count;
	}

}
