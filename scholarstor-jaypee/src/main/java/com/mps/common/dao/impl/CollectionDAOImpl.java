package com.mps.common.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.CollectionDAO;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.ArtifactCollection;
import com.mps.common.model.SessionTrackingObject;

@Repository("collectionDAO")
public class CollectionDAOImpl extends GenericDaoImpl<ArtifactCollection, Long> implements CollectionDAO, RowMapper<ArtifactCollection> {

	public CollectionDAOImpl() {
		super(ArtifactCollection.class);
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
	public ArtifactCollection mapRow(ResultSet rs, int rowNum) throws SQLException {
		ArtifactCollection artifactCollection = new ArtifactCollection();
		artifactCollection.setCollectionId(rs.getLong("artifact_collection_id"));
		artifactCollection.setCollectionCode(rs.getString("collection_code"));
		artifactCollection.setCollectionTitle(rs.getString("collection_name"));
		artifactCollection.setCollectionDescription(rs.getString("collection_description"));
		artifactCollection.setCollectionType(rs.getString("collection_type"));
		artifactCollection.setCollectionLogo(rs.getString("collection_logo"));
		artifactCollection.setPublisherCode(rs.getString("publisher_code"));
		return artifactCollection;
	}

	@Override
	public List<ArtifactCollection> getArtifactCollectionList(String publisherCode) {
		StringBuilder sb = new StringBuilder("SELECT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append("FROM artifact_collection ac, publisher p WHERE p.publisher_id = ac.publisher_id AND p.publisher_code = ?");
		return getJDBC().query(sb.toString(), this, publisherCode);
	}

	@Override
	public ArtifactCollection getCollectionDetailsById(Long collectionId) {
		StringBuilder sb = new StringBuilder("SELECT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append("FROM artifact_collection ac, publisher p WHERE p.publisher_id = ac.publisher_id AND ac.artifact_collection_id = ?");

		List<ArtifactCollection> collectionList = getJDBC().query(sb.toString(), this, collectionId);

		if (CollectionUtils.isNotEmpty(collectionList)) {
			return collectionList.get(0);
		}
		return null;
	}

	@Override
	public ArtifactCollection getCollectionDetailsByCode(String collectionCode, String publisherCode) {
		StringBuilder sb = new StringBuilder("SELECT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append("FROM artifact_collection ac, publisher p WHERE p.publisher_id = ac.publisher_id AND p.publisher_code = ? AND collection_code = ?");

		List<ArtifactCollection> collectionList = getJDBC().query(sb.toString(), this, publisherCode, collectionCode);

		if (CollectionUtils.isNotEmpty(collectionList)) {
			return collectionList.get(0);
		}
		return null;
	}

	@Override
	public ArtifactCollection getCollectionDetails(Long collectionId) {
		StringBuilder sb = new StringBuilder("SELECT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append("FROM artifact_collection ac, publisher p WHERE p.publisher_id = ac.publisher_id AND ac.collection_id = ?");

		List<ArtifactCollection> collectionList = getJDBC().query(sb.toString(), this, collectionId);

		if (CollectionUtils.isNotEmpty(collectionList)) {
			return collectionList.get(0);
		}
		return null;
	}

	@Override
	public List<ArtifactCollection> getBookSeriesList(SessionTrackingObject sto) {
		String customerType = null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder(" SELECT  distinct ac.collection_name,ac.artifact_collection_id, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append(" FROM  publisher p,artifact_collection ac ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" INNER JOIN map_collection_content mcc ON mcc.artifact_collection_id=ac.artifact_collection_id INNER JOIN map_institution_purchase mip on (mcc.artifact_id=mip.artifact_id and mip.artifact_type='"+Constants.INFO_TYPE_BOOK+ "') ");
		}

		sb.append("  WHERE p.publisher_id = ac.publisher_id AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK + "' AND ac.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' order by ac.collection_name ");

		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.SUNPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())|| customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()))) {
			sb.append(" AND mip.institute_id=" + sto.getInstitutes().get(0).getInstituteId() + " ");
		}

		return getJDBC().query(sb.toString(), this);
	}

	@Override
	public ArtifactCollection getCollectionDetailsByArtifactId(String artifactType, Long artifactId) {
		StringBuilder sb = new StringBuilder("SELECT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append(" FROM artifact_collection ac, map_collection_content mac, publisher p");
		sb.append(" WHERE p.publisher_id = ac.publisher_id");
		sb.append(" AND ac.artifact_collection_id = mac.artifact_collection_id");
		sb.append(" AND mac.artifact_type = ? AND mac.artifact_id = ?");

		List<ArtifactCollection> collectionList = getJDBC().query(sb.toString(), this, artifactType, artifactId);

		if (CollectionUtils.isNotEmpty(collectionList)) {
			return collectionList.get(0);
		}
		return null;
	}

	@Override
	public List<ArtifactCollection> getCiplaBookSeriesList(String category) {
		StringBuilder sb = new StringBuilder("SELECT DISTINCT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append(" FROM publisher p,artifact_collection ac INNER JOIN map_collection_content mcc ON mcc.artifact_collection_id=ac.artifact_collection_id ");
		sb.append(" INNER JOIN speciality_content specon  ON specon.generic_id=mcc.artifact_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append(" WHERE p.publisher_id = ac.publisher_id  AND spec.speciality_name= ? AND ac.collection_type = '" + Constants.INFO_TYPE_BOOK + "' AND ac.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'");
		return getJDBC().query(sb.toString(), this, category);
	}

	@Override
	public ArtifactCollection getCiplaCollectionDetailsById(Long collectionId, String category) {
		StringBuilder sb = new StringBuilder("SELECT ac.artifact_collection_id, ac.collection_name, ac.collection_code, ac.collection_type, ac.collection_description, ac.collection_logo, p.publisher_code ");
		sb.append("FROM  publisher p,artifact_collection ac INNER JOIN map_collection_content mcc ON mcc.artifact_collection_id=ac.artifact_collection_id INNER JOIN speciality_content specon  ON specon.generic_id=mcc.artifact_id  INNER JOIN speciality spec  ON spec.speciality_id=specon.speciality_id ");
		sb.append("WHERE p.publisher_id = ac.publisher_id AND ac.artifact_collection_id = ? AND spec.speciality_name= ? ");

		List<ArtifactCollection> collectionList = getJDBC().query(sb.toString(), this, collectionId, category);

		if (CollectionUtils.isNotEmpty(collectionList)) {
			return collectionList.get(0);
		}
		return null;
	}

}
