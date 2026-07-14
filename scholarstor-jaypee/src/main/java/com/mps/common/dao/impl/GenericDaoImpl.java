package com.mps.common.dao.impl;

import static com.mps.common.Constants.FROM;
import static com.mps.common.Constants.SELECT;
import static com.mps.common.Constants.WHERE;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.orm.ObjectRetrievalFailureException;

import com.mps.common.Constants;
import com.mps.common.QueryBuilder;
import com.mps.common.dao.GenericDao;

/**
 * @author Deepak Garg
 * @param <T>
 *            a type variable
 * @param <PK>
 *            the primary key for that type
 */
public abstract class GenericDaoImpl<T, PK extends Serializable> implements GenericDao<T, PK>, RowMapper<T> {
	/**
	 * Log variable for all child classes. Uses LogFactory.getLog(getClass())
	 * from Commons Logging
	 */

	@Value("${environment.type.staging}")
	private String environmentTypeStaging;

	public String getPublishStatusByEnvironment() {
		if (environmentTypeStaging.equals(Constants.ENVIRONMENT_TYPE_STAGING_YES)) {
			return "'Staging'";
		} else {
			return "'Live'";
		}
	}

	private final Logger log = LogManager.getLogger(getClass());

	private final Class<T> persistentClass;

	private JdbcTemplate jdbcTemplate;

	@Autowired
	public void setDataSource(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	protected JdbcTemplate getJDBC() {
		return jdbcTemplate;
	}

	/**
	 * Constructor that takes in a class to see which type of entity to persist.
	 * Use this constructor when subclassing.
	 * 
	 * @param persistentClass
	 *            the class type you'd like to persist
	 */
	public GenericDaoImpl(final Class<T> persistentClass) {
		this.persistentClass = persistentClass;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<T> getAll() {
		return jdbcTemplate.query(SELECT + getAllFields() + FROM + getTableName(), this);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<T> getAllDistinct() {
		Collection<T> result = new LinkedHashSet<T>(getAll());
		return new ArrayList<T>(result);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public T get(PK id) {
		T entity = jdbcTemplate.queryForObject(SELECT + getAllFields() + FROM + getTableName() + WHERE + getPrimaryKey() + "=?", this, id);

		if (entity == null) {
			log.warn("Uh oh, '" + this.persistentClass + "' object with id '" + id + "' not found...");
			throw new ObjectRetrievalFailureException(this.persistentClass, id);
		}

		return entity;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean exists(PK id) {
		T entity = jdbcTemplate.queryForObject(SELECT + getAllFields() + FROM + getTableName() + WHERE + getPrimaryKey() + "=?", this, id);
		return entity != null;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void update(QueryBuilder qb) {
		StringBuilder dataColumnQuery = new StringBuilder();
		List<Object> values = new ArrayList<Object>();
		List<Object> dataColumnValues = parse(dataColumnQuery, qb.getDataColumn(), ",");

		StringBuilder criteriaQuery = new StringBuilder();
		List<Object> criteriaValues = parse(criteriaQuery, qb.getCriteria(), "and");

		values.addAll(dataColumnValues);
		values.addAll(criteriaValues);

		final String strQry = "update " + getTableName() + " set " + dataColumnQuery.toString() + WHERE + criteriaQuery.toString();

		jdbcTemplate.update(strQry, values.toArray());
	}

	@Override
	public List<Map<String, Object>> getObjects(QueryBuilder qb) throws Exception {
		StringBuilder criteriaQuery = new StringBuilder();
		Map<String, Object> criteriaQueryMap = qb.getCriteria();
		List<Object> values = parse(criteriaQuery, criteriaQueryMap, "and");

		final String strQry;
		if (qb.getSelectQuery().isEmpty()) {
			throw new Exception();
		} else {
			strQry = SELECT + qb.getSelectQuery() + FROM + getTableName() + WHERE + criteriaQuery.toString();
		}

		log.info("Qry :" + strQry);
		qb.clear();

		List<Map<String, Object>> list = null;
		try {
			list = jdbcTemplate.queryForList(strQry, values.toArray());
		} catch (Exception e) {
			log.trace("", e);
		}

		return list;
	}

	@Override
	public List<T> getPartialObject(QueryBuilder qb) {
		StringBuilder criteriaQuery = new StringBuilder();
		Map<String, Object> criteriaQueryMap = qb.getCriteria();
		List<Object> values = parse(criteriaQuery, criteriaQueryMap, "and");

		final String strQry;
		if (qb.getSelectQuery().isEmpty()) {
			strQry = SELECT + getAllFields() + FROM + getTableName() + WHERE + criteriaQuery.toString();
		} else {
			strQry = SELECT + qb.getSelectQuery() + FROM + getTableName() + WHERE + criteriaQuery.toString();
		}

		log.info("Qry :" + strQry);
		qb.clear();

		List<T> list = null;
		try {
			list = jdbcTemplate.query(strQry, this, values.toArray());
		} catch (Exception e) {
			log.trace("", e);
		}

		return list;
	}

	private final List<Object> parse(StringBuilder query, Map<String, Object> map, String conjuction) {
		boolean blnFlag = false;
		List<Object> values = new ArrayList<Object>();
		if (!map.isEmpty()) {
			for (Map.Entry<String, Object> entry : map.entrySet()) {
				if (blnFlag) {
					query.append(" " + conjuction + " ");
				}
				query.append(entry.getKey() + " = ?");
				blnFlag = true;
				values.add(entry.getValue());
			}
		}
		return values;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void remove(PK id) {
		jdbcTemplate.update("delete" + FROM + getTableName() + WHERE + getPrimaryKey() + "=?", id);
	}
}
