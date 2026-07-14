package com.mps.common.dao.impl;

import static com.mps.common.Constants.LOOP_INT_1;
import static com.mps.common.Constants.LOOP_INT_2;
import static com.mps.common.Constants.LOOP_INT_3;
import static com.mps.common.Constants.LOOP_INT_4;
import static com.mps.common.Constants.LOOP_INT_5;
import static com.mps.common.Constants.LOOP_INT_6;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.apache.commons.lang3.ArrayUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mps.common.Constants;
import com.mps.common.dao.UserAlertDao;
import com.mps.common.model.AlertType;
import com.mps.common.model.UserAlertDTO;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.journal.dao.mapper.AlertTypeMapper;
import com.mps.journal.model.JournalAlertDTO;

@Repository("userAlertDao")
public class UserAlertDaoImpl extends GenericDaoImpl<UserAlertDTO, Long> implements UserAlertDao, RowMapper<UserAlertDTO> {

	public UserAlertDaoImpl() {
		super(UserAlertDTO.class);
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return "user_alert_id";
	}

	@Override
	public String getFields() {
		return "user_id, publisher_id, alert_type_id, ext_generic_id, created_by, created_date";
	}

	@Override
	public String getAllFields() {
		return getPrimaryKey() + "," + getFields();
	}

	@Override
	@Transactional
	public UserAlertDTO mapRow(ResultSet rs, int arg1) throws SQLException {
		UserAlertDTO userAlertDTO = new UserAlertDTO();
		userAlertDTO.setAlertId(rs.getLong("user_alert_id"));
		userAlertDTO.setPublisherId(rs.getLong("publisher_id"));
		userAlertDTO.setAlertTypeId(rs.getLong("alert_type_id"));
		userAlertDTO.setAlertType(rs.getString("alert_type"));

		if (Constants.ALERT_TYPE_JOURNAL.equals(userAlertDTO.getAlertType())) {
			userAlertDTO.setJournalId(rs.getLong("ext_generic_id"));
			userAlertDTO.setJournalName(rs.getString("setting_value"));
			userAlertDTO.setJournalSubjectId(rs.getInt("taxonomy_id"));
			userAlertDTO.setJournalSubjectName(rs.getString("subject_name"));
		} else {
			userAlertDTO.setJournalId(rs.getLong("ext_generic_id"));
			userAlertDTO.setSubjectCatCode(rs.getString("subject_code"));
			userAlertDTO.setSubjectCatName(rs.getString("subject_name"));
			userAlertDTO.setSubjectCatLevel(rs.getInt("level"));
			userAlertDTO.setSubjectCatParentId(rs.getLong("parent_id"));
		}

		userAlertDTO.setRegistered(true);

		return userAlertDTO;
	}

	@Override
	@Transactional
	public List<UserAlertDTO> getUserAlertsForSubjects(Long userId) throws DataAccessException {
		StringBuilder queryStr = new StringBuilder("SELECT ualrt.user_alert_id, ualrt.publisher_id, ualrt.alert_type_id, alrtt.alert_type, ualrt.ext_generic_id, jrn.journal_id, jrn.journal_title, txn.taxonomy_id, txn.subject_name ");
		queryStr.append("FROM user_alert ualrt JOIN(ref_alert_type alrtt, journal jrn, map_journal_taxonomy mjt, taxonomy txn) ON (ualrt.alert_type_id = alrtt.alert_type_id AND ualrt.ext_generic_id = jrn.journal_id AND mjt.journal_id = jrn.journal_id AND mjt.taxonomy_id = txn.taxonomy_id) ");
		queryStr.append("WHERE alrtt.alert_type = '" + Constants.ALERT_TYPE_JOURNAL + "' AND jrn.display_status= '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND ualrt.user_id = ? ");
		queryStr.append("ORDER BY txn.subject_name");
		return getJDBC().query(queryStr.toString(), new Object[] { userId }, this);
	}

	@Override
	public int[] saveUpdateUserAlerts(List<UserAlertDTO> userAlerts, Long userId) throws Exception {
		deleteAllUserAlerts(userId);
		int[] count = null;
		for (UserAlertDTO userAlertDTO : userAlerts) {
			count = saveUserAlerts(userAlertDTO, userId);
		}
		return count;
	}

	public void deleteAllUserAlerts(Long userId) {
		StringBuilder queryStr = new StringBuilder("DELETE FROM user_alert WHERE user_id = ?");
		getJDBC().update(queryStr.toString(), new Object[] { userId });
	}

	public int[] saveUserAlerts(final UserAlertDTO userAlertDTO, final Long userId) throws DataAccessException {
		return getJDBC().batchUpdate("INSERT INTO user_alert(" + getFields() + ") VALUES(?,?,?,?,?,?)", new BatchPreparedStatementSetter() {
			@Override
			public void setValues(PreparedStatement ps, int temp) throws SQLException {
				ps.setLong(LOOP_INT_1, userId);
				ps.setLong(LOOP_INT_2, userAlertDTO.getPublisherId());
				ps.setLong(LOOP_INT_3, userAlertDTO.getAlertTypeId());
				if (Constants.ALERT_TYPE_SUBJECT.equals(userAlertDTO.getAlertType())) {
					ps.setLong(LOOP_INT_4, userAlertDTO.getSubjectCatId());
				} else {
					ps.setLong(LOOP_INT_4, userAlertDTO.getJournalId());
				}
				ps.setInt(LOOP_INT_5, 0);
				ps.setDate(LOOP_INT_6, LocalDateUtil.getSQLDate(LocalDate.now()));
			}

			@Override
			public int getBatchSize() {
				return 1;
			}
		});
	}

	@Override
	public List<AlertType> getAllAlertTypes() throws DataAccessException {
		return getJDBC().query("SELECT alert_type_id, alert_type FROM ref_alert_type", new AlertTypeMapper());
	}

	@Override
	public int checkUserSubscribedJournalAlert(UserAlertDTO userAlertDTO) throws DataAccessException {
		StringBuilder query = new StringBuilder("SELECT COUNT(1) FROM user_alert ua,ref_alert_type ref WHERE user_id= ? ");
		query.append("AND ref.alert_type='" + Constants.ALERT_TYPE_JOURNAL + "' AND ua.alert_type_id = ref.alert_type_id AND ext_generic_id = ?");
		return getJDBC().queryForObject(query.toString(), new Object[] { userAlertDTO.getUserAlertId(), userAlertDTO.getJournalId() }, Integer.class);
	}

	@Override
	public int insertUserSubscribedJournalAlert(UserAlertDTO userAlertDTO) throws DataAccessException {
		StringBuilder sql = new StringBuilder("INSERT INTO user_alert (user_id, publisher_id,alert_type_id,ext_generic_id,created_by) VALUES (?,?,?,?,?)");
		return getJDBC().update(sql.toString(), new Object[] { userAlertDTO.getUserAlertId(), userAlertDTO.getPublisherId(), userAlertDTO.getAlertTypeId(), userAlertDTO.getJournalId(), 1 });
	}

	public int saveJournalAlert(List<UserAlertDTO> userAlertDTOs) {
		int count = 0;
		for (UserAlertDTO userAlertDTO : userAlertDTOs) {
			count += insertUserSubscribedJournalAlert(userAlertDTO);
		}
		return count;
	}

	@Override
	public int saveJournalEAlert(JournalAlertDTO journalAlertDTO) {
		StringBuilder sql = new StringBuilder("INSERT INTO ealert (journal_id, email, first_name, last_name, city, state, pincode, phone, fax, country_id) VALUES (?,?,?,?,?,?,?,?,?,?)");
		return getJDBC().update(sql.toString(), new Object[] { journalAlertDTO.getJournalId(), journalAlertDTO.getEmail(), journalAlertDTO.getFirstName(), journalAlertDTO.getLastName(), journalAlertDTO.getCity(), journalAlertDTO.getState(), journalAlertDTO.getPostalCode(),
				journalAlertDTO.getPhone(), journalAlertDTO.getFax(), journalAlertDTO.getCountryId() });
	}

	@Override
	public int saveHomeEAlert(String name, String email, String presentAffiliation, String[] eAlertSpeciality, String isCiplaUser) {
		StringBuilder sql = new StringBuilder("INSERT INTO register_alert (name, email, present_affiliation, cipla_user) VALUES (?,?,?,?)");
		getJDBC().update(sql.toString(), new Object[] { name, email, presentAffiliation, isCiplaUser });

		String query = "SELECT MAX(alert_id) FROM register_alert";
		int abc = getJDBC().queryForObject(query, Integer.class);

		StringBuilder catSpeIds = new StringBuilder("INSERT INTO register_alert_speciality(alert_id, category_id, speciality_id) VALUES (?,?,?)");
		if (ArrayUtils.isNotEmpty(eAlertSpeciality)) {
			for (String id : eAlertSpeciality) {
				getJDBC().update(catSpeIds.toString(), new Object[] { abc, id.split("~~~")[0], id.split("~~~")[1] });
			}
		}
		return abc;
	}

}
