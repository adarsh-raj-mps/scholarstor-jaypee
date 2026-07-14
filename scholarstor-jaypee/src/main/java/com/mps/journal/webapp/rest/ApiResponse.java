package com.mps.journal.webapp.rest;

import java.util.List;

public class ApiResponse {

	private String Status;
	private String Message;
	private List<Data> data;

	public String getStatus() {
		return Status;
	}

	public void setStatus(String status) {
		this.Status = status;
	}

	public String getMessage() {
		return Message;
	}

	public void setMessage(String message) {
		this.Message = message;
	}

	public List<Data> getData() {
		return data;
	}

	public void setData(List<Data> data) {
		this.data = data;
	}

	@Override
	public String toString() {
		return "ApiResponse [status=" + Status + ", message=" + Message + ", data=" + data + "]";
	}

}