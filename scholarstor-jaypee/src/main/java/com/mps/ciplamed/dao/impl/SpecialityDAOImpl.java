package com.mps.ciplamed.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.ciplamed.dao.SpecialityDAO;
import com.mps.ciplamed.model.Speciality;
import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;

@Repository("specialityDAO")
public class SpecialityDAOImpl extends GenericDaoImpl<Speciality, Long> implements SpecialityDAO, RowMapper<Speciality> {

	public SpecialityDAOImpl() {
		super(Speciality.class);
	}

	@Override
	public String getTableName() {
		return null;
	}

	@Override
	public String getPrimaryKey() {
		return null;
	}

	@Override
	public String getFields() {
		return null;
	}

	@Override
	public String getAllFields() {
		return null;
	}

	@Override
	public Speciality mapRow(ResultSet rs, int arg1) throws SQLException {
		Speciality speciality = new Speciality();
		speciality.setSpecialityId(rs.getLong("speciality_id"));
		speciality.setSpecialityName(rs.getString("speciality_name"));
		speciality.setSpecialityLogo(rs.getString("speciality_logo"));
		return speciality;
	}

	@Override
	public Speciality getSpecialityDetail(String specialityName) {
		StringBuilder sb = new StringBuilder(" SELECT speciality_id, s.speciality_name, s.speciality_logo  FROM speciality s");
		sb.append(" WHERE s.speciality_name = ? ");
		sb.append(" AND s.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");

		List<Speciality> specialityList = getJDBC().query(sb.toString(), this, specialityName);

		if (specialityList != null && !specialityList.isEmpty()) {
			return specialityList.get(0);
		}
		return null;
	}

}