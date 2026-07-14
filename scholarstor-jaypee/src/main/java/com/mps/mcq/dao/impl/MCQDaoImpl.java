package com.mps.mcq.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.SessionTrackingObject;
import com.mps.mcq.dao.MCQDao;
import com.mps.mcq.model.MCQ;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQSubject;

@Repository("mcqDAO")
public class MCQDaoImpl extends GenericDaoImpl<MCQ, Long> implements MCQDao, RowMapper<MCQ> {

	public MCQDaoImpl() {
		super(MCQ.class);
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
	public MCQ mapRow(ResultSet arg0, int arg1) throws SQLException {
		return null;
	}

	@Override
	public long getQuestionCount() {
		StringBuilder sb = new StringBuilder("SELECT COUNT(mcq_id) AS no_of_questions FROM mcq WHERE display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		return getJDBC().queryForObject(sb.toString(), new SingleColumnRowMapper<Long>(Long.class));
	}

	@Override
	public List<MCQSubject> getMCQSubjects(SessionTrackingObject sto) {
		StringBuilder sb = new StringBuilder();
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" SELECT t.taxonomy_id, t.subject_name, count(DISTINCT mmt.mcq_id) as mcq_count FROM  map_mcq_taxonomy mmt, taxonomy t,mcq m ");
			sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id ");
			sb.append(" INNER JOIN map_institution_purchase mip on (mbt.book_id=mip.artifact_id ) ");
			/*sb.append(" INNER JOIN (speciality_content sc,speciality sp) ON (sc.generic_id=mbt.book_id AND sc.speciality_id=sp.speciality_id) ");*/
			sb.append(" WHERE t.taxonomy_id = mmt.taxonomy_id  AND mmt.mcq_id = m.mcq_id  AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			sb.append(" GROUP BY t.taxonomy_id, t.subject_name ");
			sb.append(" ORDER BY t.subject_name");
		}else {
		sb.append(" SELECT t.taxonomy_id, t.subject_name, count(mmt.mcq_id) as mcq_count FROM taxonomy t, map_mcq_taxonomy mmt, mcq m");
		sb.append(" WHERE t.taxonomy_id = mmt.taxonomy_id");
		sb.append(" AND mmt.mcq_id = m.mcq_id");
		sb.append(" AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" GROUP BY t.taxonomy_id, t.subject_name");
		sb.append(" ORDER BY t.subject_name");
		}

		return getJDBC().query(sb.toString(), new RowMapper<MCQSubject>() {
			@Override
			public MCQSubject mapRow(ResultSet rs, int rownumber) throws SQLException {
				MCQSubject subject = new MCQSubject();
				subject.setSubjectId(rs.getLong("taxonomy_id"));
				subject.setSubjectName(rs.getString("subject_name"));
				subject.setCount(rs.getInt("mcq_count"));
				return subject;
			}
		});

	}

	@Override
	public List<MCQAnswer> getMCQAnswersOptions(Long mcqId) {
		StringBuilder sb = new StringBuilder("SELECT m.mcq_id, mma.mcq_answer_id, mma.answer_description, mma.correct_answer, mma.answer_sequence, ");
		sb.append(" mai.mcq_answer_image_id,mai.image_file_name  AS fileName,m.image_based ");
		sb.append(" FROM mcq_answer mma JOIN mcq m ON mma.mcq_id = m.mcq_id LEFT join mcq_answer_images mai");
		sb.append(" on mai.mcq_answer_id  = mma.mcq_answer_id");
		sb.append(" WHERE m.mcq_id = ? AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' AND mma.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" ORDER BY mma.answer_sequence");

		List<MCQAnswer> mcqAnswers = getJDBC().query(sb.toString(), new Object[] { mcqId }, new RowMapper<MCQAnswer>() {
			@Override
			public MCQAnswer mapRow(ResultSet rs, int rownumber) throws SQLException {
				MCQAnswer mcqAnswer = new MCQAnswer();
				mcqAnswer.setMcqId(rs.getLong("mcq_id"));
				mcqAnswer.setAnswerId(rs.getLong("mcq_answer_id"));
				mcqAnswer.setAnswerText(rs.getString("answer_description"));
				mcqAnswer.setCorrectAnswer(rs.getString("correct_answer"));
				mcqAnswer.setAnswerSequence(rs.getString("answer_sequence"));
				mcqAnswer.setMcqAnswerImageId(rs.getLong("mcq_answer_image_id"));
				if (rs.getString("fileName") != null) {
					mcqAnswer.setAnswerImages(rs.getString("fileName"));
				}
				mcqAnswer.setImageBased(rs.getString("image_based"));
				return mcqAnswer;
			}
		});

		if (CollectionUtils.isNotEmpty(mcqAnswers)) {
			return mcqAnswers;
		}

		return null;
	}

	@Override
	public List<MCQ> getQuestionList(long subId, long noOfQuestions,SessionTrackingObject sto) {
		String customerType = null;
		List<MCQ> mcqList=null;
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		
		
		//Fetching subjectName=NEET PG else Test for other subject
		String subjectName = getJDBC().query("SELECT subject_name FROM taxonomy WHERE taxonomy_id = ? AND LEVEL = 0",(rs, rowNum) -> rs.getString(1),subId)
					    .stream().findFirst().orElse("Test");
	
		StringBuilder sb = new StringBuilder("SELECT m.mcq_id, m.mcq_description, m.image_based, GROUP_CONCAT(mi.image_file_name SEPARATOR '~~~') AS fileName, m.multiple_answer");
		sb.append(" FROM mcq m ");
		//subId==158 is the taxonomyid of Image Based Question
		if(subId==158) {
		//	sb.append(" JOIN map_mcq_taxonomy mmt ON m.mcq_id = mmt.mcq_id ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id ");
			sb.append(" INNER JOIN map_institution_purchase mip on (mbt.book_id=mip.artifact_id ) ");
			}
			sb.append(" LEFT JOIN mcq_images mi ON mi.mcq_id = m.mcq_id ");
			//sb.append(" WHERE m.mcq_id = mmt.mcq_id");
			sb.append("WHERE m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' "); 
			sb.append("AND m.image_based='Y'"); 
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
				sb.append(" AND mip.institute_id="+sto.getInstitutes().get(0).getInstituteId()+" and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");	
			}
			//sb.append("  AND mmt.taxonomy_id = ? ");
			sb.append("  GROUP BY m.mcq_id ORDER BY RAND() DESC LIMIT " + noOfQuestions);
			    mcqList = getJDBC().query(sb.toString(), new RowMapper<MCQ>() {
				@Override
				public MCQ mapRow(ResultSet rs, int rownumber) throws SQLException {
					MCQ mcq = new MCQ();
					mcq.setMcqId(rs.getLong("mcq_id"));
					mcq.setQuestionTitle(rs.getString("mcq_description"));
					mcq.setQuestionImages(StringUtils.isNotEmpty(rs.getString("fileName")) ? Arrays.asList(rs.getString("fileName").split("~~~")) : null);
					mcq.setImageBased(rs.getString("image_based"));
					mcq.setMultipleAnswer(rs.getString("multiple_answer"));

					return mcq;
				}
			});
		}else {
			sb.append(" JOIN map_mcq_taxonomy mmt ON m.mcq_id = mmt.mcq_id ");
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id ");
			sb.append(" INNER JOIN map_institution_purchase mip on (mbt.book_id=mip.artifact_id ) ");
			}
			sb.append(" LEFT JOIN mcq_images mi ON mi.mcq_id = m.mcq_id ");
			sb.append(" WHERE m.mcq_id = mmt.mcq_id AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
			
			if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
				sb.append(" AND mip.institute_id="+sto.getInstitutes().get(0).getInstituteId()+" and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");	
			}
			if(subjectName.equals("NEET PG")) {
				sb.append("  AND mmt.parent_taxonomy_id = ? GROUP BY m.mcq_id ORDER BY RAND() DESC LIMIT " + noOfQuestions);
			}else {
				sb.append("  AND mmt.taxonomy_id = ? GROUP BY m.mcq_id ORDER BY RAND() DESC LIMIT " + noOfQuestions);
			}
			
			mcqList = getJDBC().query(sb.toString(), new Object[] { subId }, new RowMapper<MCQ>() {
				@Override
				public MCQ mapRow(ResultSet rs, int rownumber) throws SQLException {
					MCQ mcq = new MCQ();
					mcq.setMcqId(rs.getLong("mcq_id"));
					mcq.setQuestionTitle(rs.getString("mcq_description"));
					mcq.setQuestionImages(StringUtils.isNotEmpty(rs.getString("fileName")) ? Arrays.asList(rs.getString("fileName").split("~~~")) : null);
					mcq.setImageBased(rs.getString("image_based"));
					mcq.setMultipleAnswer(rs.getString("multiple_answer"));

					return mcq;
				}
			});
		}
		//sb.append(" JOIN map_mcq_taxonomy mmt ON m.mcq_id = mmt.mcq_id ");
		//if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
		//sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id ");
		//sb.append(" INNER JOIN map_institution_purchase mip on (mbt.book_id=mip.artifact_id ) ");
		//}
		//sb.append(" LEFT JOIN mcq_images mi ON mi.mcq_id = m.mcq_id ");
		//sb.append(" WHERE m.mcq_id = mmt.mcq_id AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "' ");
		
		//if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
		//	sb.append(" AND mip.institute_id="+sto.getInstitutes().get(0).getInstituteId()+" and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");	
		//}
		//sb.append("  AND mmt.taxonomy_id = ? GROUP BY m.mcq_id ORDER BY RAND() DESC LIMIT " + noOfQuestions);
	

		if (CollectionUtils.isNotEmpty(mcqList)) {
			return mcqList;
		}

		return null;
	}

	@Override
	public List<MCQSubject> getMCQSubjectsForCipla(String category) {
		StringBuilder sb = new StringBuilder(" SELECT t.taxonomy_id, t.subject_name, count(DISTINCT mmt.mcq_id) as mcq_count FROM  map_mcq_taxonomy mmt, taxonomy t,mcq m ");
		sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id ");
		sb.append(" INNER JOIN (speciality_content sc,speciality sp) ON (sc.generic_id=mbt.book_id AND sc.speciality_id=sp.speciality_id) ");
		sb.append(" WHERE t.taxonomy_id = mmt.taxonomy_id  AND mmt.mcq_id = m.mcq_id  AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" GROUP BY t.taxonomy_id, t.subject_name ");
		sb.append(" ORDER BY t.subject_name");

		return getJDBC().query(sb.toString(), new RowMapper<MCQSubject>() {
			@Override
			public MCQSubject mapRow(ResultSet rs, int rownumber) throws SQLException {
				MCQSubject subject = new MCQSubject();
				subject.setSubjectId(rs.getLong("taxonomy_id"));
				subject.setSubjectName(rs.getString("subject_name"));
				subject.setCount(rs.getInt("mcq_count"));
				return subject;
			}
		});

	}

	@Override
	public List<MCQSubject> getMCQSubjectByCategory(SessionTrackingObject sto, String category) {
		StringBuilder sb = new StringBuilder();
		String customerType="";
		Long parent_taxonomy_id = null;
		if (category != null && !category.trim().isEmpty()) {
			String sql = "SELECT taxonomy_id FROM taxonomy WHERE subject_name = ? AND LEVEL = 0";
			parent_taxonomy_id = getJDBC().queryForObject(sql, new Object[] { category }, Long.class);
		}
		
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) || customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString()) || customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" SELECT t.taxonomy_id, t.subject_name, count(DISTINCT mmt.mcq_id) as mcq_count FROM  map_mcq_taxonomy mmt, taxonomy t,mcq m ");
			sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id ");
			sb.append(" INNER JOIN map_institution_purchase mip on (mbt.book_id=mip.artifact_id ) ");
			/*sb.append(" INNER JOIN (speciality_content sc,speciality sp) ON (sc.generic_id=mbt.book_id AND sc.speciality_id=sp.speciality_id) ");*/
			sb.append(" WHERE t.taxonomy_id = mmt.taxonomy_id  AND mmt.mcq_id = m.mcq_id  AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() + " and mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			sb.append(" GROUP BY t.taxonomy_id, t.subject_name ");
			sb.append(" ORDER BY t.subject_name");
		}else {
		sb.append(" SELECT t.taxonomy_id, t.subject_name, count(mmt.mcq_id) as mcq_count FROM taxonomy t, map_mcq_taxonomy mmt, mcq m");
		sb.append(" WHERE t.taxonomy_id = mmt.taxonomy_id");
		sb.append(" AND mmt.mcq_id = m.mcq_id");
		if (parent_taxonomy_id != null) {
		sb.append(" AND mmt.parent_taxonomy_id='"+parent_taxonomy_id+"'");
		}
		sb.append(" AND m.display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
		sb.append(" GROUP BY t.taxonomy_id, t.subject_name");
		sb.append(" ORDER BY t.subject_name");
		}

		return getJDBC().query(sb.toString(), new RowMapper<MCQSubject>() {
			@Override
			public MCQSubject mapRow(ResultSet rs, int rownumber) throws SQLException {
				MCQSubject subject = new MCQSubject();
				subject.setSubjectId(rs.getLong("taxonomy_id"));
				subject.setSubjectName(rs.getString("subject_name"));
				subject.setCount(rs.getInt("mcq_count"));
				return subject;
			}
		});

	}

	@Override
	public long getImageBasedQuestionsCount(String category) {
	    int parent_taxonomy_id = 0;

	    if ("Medicine".equalsIgnoreCase(category)) {
	        parent_taxonomy_id = 1;
	    } else if ("Nursing".equalsIgnoreCase(category)) {
	        parent_taxonomy_id = 2;
	    } else if ("Dentistry".equalsIgnoreCase(category)) {
	        parent_taxonomy_id = 3;
	    }
	    else if("NEET SS".equalsIgnoreCase(category)) {
	    	parent_taxonomy_id = 182;
	    }
	    else if("NEET PG".equalsIgnoreCase(category)){
	    	parent_taxonomy_id = 181;
	    }
	    

	    StringBuilder sb = new StringBuilder("SELECT COUNT(m.mcq_id) AS no_of_questions FROM mcq m JOIN map_mcq_taxonomy mmt ON m.mcq_id = mmt.mcq_id WHERE mmt.parent_taxonomy_id = ? AND m.image_based = 'Y' AND display_status = '" + Constants.DISPLAY_STATUS_ACTIVE + "'");
	    return getJDBC().queryForObject(sb.toString(),new SingleColumnRowMapper<Long>(Long.class),parent_taxonomy_id);
	}

	public Long getCategoryIdByName(String category) {
	    String sql = "SELECT taxonomy_id FROM taxonomy WHERE subject_name=? AND LEVEL=0";
	    try {
	        return getJDBC().queryForObject(sql, new Object[]{category}, Long.class);
	    } catch (Exception e) {
	        return null;
	    }
	}


	

}