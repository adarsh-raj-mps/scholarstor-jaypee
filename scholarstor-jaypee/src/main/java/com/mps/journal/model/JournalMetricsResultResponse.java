package com.mps.journal.model;

import java.io.Serializable;
import java.util.List;

public class JournalMetricsResultResponse implements Serializable {
	private static final long serialVersionUID = -6495666216831394920L;

	private List<JournalMetricsImpactFactor> SNIPList;
	private List<JournalMetricsImpactFactor> SJRList;
	private List<JournalMetricsImpactFactor> IPPList;

	public List<JournalMetricsImpactFactor> getSNIPList() {
		return SNIPList;
	}

	public void setSNIPList(List<JournalMetricsImpactFactor> sNIPList) {
		SNIPList = sNIPList;
	}

	public List<JournalMetricsImpactFactor> getSJRList() {
		return SJRList;
	}

	public void setSJRList(List<JournalMetricsImpactFactor> sJRList) {
		SJRList = sJRList;
	}

	public List<JournalMetricsImpactFactor> getIPPList() {
		return IPPList;
	}

	public void setIPPList(List<JournalMetricsImpactFactor> iPPList) {
		IPPList = iPPList;
	}

}
