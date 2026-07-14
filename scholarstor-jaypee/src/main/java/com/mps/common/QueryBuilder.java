package com.mps.common;

import java.util.HashMap;
import java.util.Map;

public final class QueryBuilder {
	private StringBuilder strSelect = new StringBuilder();
	private Map<String, Object> dataColumn = new HashMap<>();
	private Map<String, Object> criteria = new HashMap<>();

	public void appendQuery(String query) {
		strSelect.append(query);
	}

	public QueryBuilder addCriteria(String key, Object value) {
		criteria.put(key, value);
		return this;
	}

	public QueryBuilder addDataColumn(String key, Object value) {
		dataColumn.put(key, value);
		return this;
	}

	/**
	 * @return the strSelect
	 */
	public String getSelectQuery() {
		return strSelect.toString();
	}

	/**
	 * @return the criteria
	 */
	public Map<String, Object> getCriteria() {
		return criteria;
	}

	/**
	 * @return the dataColumn
	 */
	public Map<String, Object> getDataColumn() {
		return dataColumn;
	}

	public void clear() {
		strSelect.setLength(0);
		criteria.clear();
		dataColumn.clear();
	}

	/*
	 * private JdbcTemplate jdbcTemplate;
	 *//**
		 * @return the jdbcTemplate
		 */
	/*
	 * public JdbcTemplate getJdbcTemplate() { return jdbcTemplate; }
	 *//**
		 * @param jdbcTemplate
		 *            the jdbcTemplate to set
		 */
	/*
	 * public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
	 * this.jdbcTemplate = jdbcTemplate; }
	 */

	/*
	 * public void update() { StringBuilder dataColumnQuery = new
	 * StringBuilder(); List<Object> dataList = parse(dataColumnQuery,
	 * dataColumn, ","); StringBuilder criteriaQuery = new StringBuilder();
	 * List<Object> columnList = parse(criteriaQuery, criteria, "and");
	 * List<Object> values = new ArrayList<Object>(); values.addAll(dataList);
	 * values.addAll(columnList);
	 * 
	 * final String strQry = "update " + getTableName() + " set " +
	 * dataColumnQuery.toString() + " where " + criteriaQuery.toString();
	 * 
	 * jdbcTemplate.update(strQry, values.toArray()); }
	 * 
	 * private List<Object> parse(StringBuilder query, Map<String, Object>
	 * map, String conjuction) { boolean blnFlag = false; List<Object> values =
	 * new ArrayList<Object>(); if (!map.isEmpty()) { for (Map.Entry<String,
	 * Object> entry : map.entrySet()) { if (blnFlag) { query.append(" " +
	 * conjuction + " "); } query.append(entry.getKey() + " = ?"); blnFlag =
	 * true; values.add(entry.getValue()); } } return values; }
	 */
}
