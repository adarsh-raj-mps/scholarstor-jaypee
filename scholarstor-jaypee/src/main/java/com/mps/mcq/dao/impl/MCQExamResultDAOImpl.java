package com.mps.mcq.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SingleColumnRowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.mps.common.Constants;
import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.common.enums.CustomerType;
import com.mps.common.model.FavouriteDTO;
import com.mps.common.model.SessionTrackingObject;
import com.mps.common.webapp.util.LocalDateUtil;
import com.mps.mcq.dao.MCQExamResultDAO;
import com.mps.mcq.model.MCQAnswer;
import com.mps.mcq.model.MCQExamQuestion;
import com.mps.mcq.model.MCQExamResult;

@Repository("mcqExamResultDAO")
public class MCQExamResultDAOImpl extends GenericDaoImpl<MCQExamResult, Long> implements MCQExamResultDAO, RowMapper<MCQExamResult> {

	public MCQExamResultDAOImpl() {
		super(MCQExamResult.class);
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
	public MCQExamResult mapRow(ResultSet rs, int arg1) throws SQLException {
		MCQExamResult mcqExamResult = new MCQExamResult();
		mcqExamResult.setExamResultId(rs.getLong("exam_result_id"));
		mcqExamResult.setSpeciality(rs.getString("speciality"));
		mcqExamResult.setTotalQuestions(rs.getInt("total_questions"));
		mcqExamResult.setUnattemptedQuestions(rs.getInt("unattempted_questions"));
		mcqExamResult.setAttemptedQuestions(rs.getInt("attempted_questions"));
		mcqExamResult.setCorrectAnswers(rs.getInt("correct_answers"));
		mcqExamResult.setIncorrectAnswers(rs.getInt("incorrect_answers"));

		String examDate = LocalDateUtil.formatDateTime(rs.getTimestamp("exam_date").toLocalDateTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
		mcqExamResult.setExamDate(examDate);
		return mcqExamResult;
	}

	@Override
	public MCQExamResult getMCQExamResultDetails(long examId) {
		StringBuilder sb = new StringBuilder("SELECT exam_result_id, speciality, total_questions, unattempted_questions, attempted_questions, correct_answers, incorrect_answers, exam_date");
		sb.append(" FROM mcq_exam_result");
		sb.append(" WHERE exam_result_id = ?");

		List<MCQExamResult> mcqExamResult = getJDBC().query(sb.toString(), this, examId);

		if (CollectionUtils.isNotEmpty(mcqExamResult)) {
			return mcqExamResult.get(0);
		}

		return null;
	}

	@Override
	public List<MCQExamQuestion> getMCQExamQuestions(long examId) {
		StringBuilder sb = new StringBuilder(" SELECT merm.sequence_number, m.mcq_id, m.mcq_description, m.image_based, GROUP_CONCAT(DISTINCT mi.image_file_name SEPARATOR '~~~') AS fileName, m.multiple_answer, GROUP_CONCAT(DISTINCT merm.given_answer SEPARATOR ',') AS given_answer, GROUP_CONCAT(DISTINCT ma.answer_sequence SEPARATOR ',') AS answer_sequence,c.chapter_id,b.isbn,c.chapter_file_name ");
		sb.append(" FROM map_exam_result_mcq merm");
		sb.append(" JOIN mcq m ON merm.mcq_id = m.mcq_id ");
		sb.append(" LEFT JOIN mcq_images mi ON mi.mcq_id = m.mcq_id ");
		sb.append(" LEFT JOIN mcq_answer ma ON ma.mcq_answer_id = merm.given_answer ");
		sb.append(" LEFT JOIN map_mcq_chapter mmc ON m.mcq_id = mmc.mcq_id ");
		sb.append(" LEFT JOIN chapter c ON mmc.chapter_id = c.chapter_id ");
		sb.append(" LEFT JOIN book b ON c.book_id = b.book_id");
		sb.append(" WHERE merm.exam_result_id = ? ");
		sb.append(" GROUP BY merm.sequence_number, m.mcq_id ,c.chapter_id");
		sb.append(" ORDER BY merm.sequence_number ");

		List<MCQExamQuestion> mcqList = getJDBC().query(sb.toString(), new Object[] { examId }, new RowMapper<MCQExamQuestion>() {
			@Override
			public MCQExamQuestion mapRow(ResultSet rs, int rownumber) throws SQLException {
				MCQExamQuestion mcq = new MCQExamQuestion();
				mcq.setMcqId(rs.getLong("mcq_id"));
				mcq.setQuestionTitle(rs.getString("mcq_description"));
				mcq.setImageBased(rs.getString("image_based"));
				mcq.setQuestionImages(StringUtils.isNotEmpty(rs.getString("fileName")) ? Arrays.asList(rs.getString("fileName").split("~~~")) : null);
				mcq.setMultipleAnswer(rs.getString("multiple_answer"));
				mcq.setGivenAnswer(rs.getString("given_answer"));
				mcq.setAnswersequence(rs.getString("answer_sequence"));

				/*int answerVal = 0;
				if(rs.getString("answer_sequence")!=null) {
					String answer = rs.getString("answer_sequence");
					char answerChar = answer.charAt(0);
					switch(answerChar) {
				     case 'A' :
				    	answerVal = 1;
				        break;
				     case 'B' :
				    	answerVal = 2;
				        break;
				     case 'C' :
				    	answerVal = 3;
				        break;
				     case 'D' :
				    	answerVal = 4;
				        break;
				     case 'E' :
				    	answerVal = 5;
				    	break;
				     case 'F' :
				    	answerVal = 6;
					    break;
				     default :
				    	answerVal = 0;
				  }
				}
				//				mcq.setSequenceNumber(answerVal);
				mcq.setMultipleSequenceNumber(""+answerVal);*/
				mcq.setMultipleSequenceNumber(rs.getString("answer_sequence"));
				mcq.setChapterId(rs.getLong("chapter_id"));
				mcq.setIsbn(rs.getString("isbn"));
				mcq.setFileNamePrefix(rs.getString("chapter_file_name"));
				return mcq;
			}
		});

		if (CollectionUtils.isNotEmpty(mcqList)) {

			/*for(int a=0; a< mcqList.size(); a++) {
				String newGivenAnswerSeq = "";
				if(mcqList.get(a).getMultipleAnswer().equalsIgnoreCase("Y")){
					// select GROUP_CONCAT(ma.answer_sequence SEPARATOR ',') AS answer_sequence from mcq_answer ma where mcq_answer_id IN (361738,361739);
					String givenAnswersIds = mcqList.get(a).getGivenAnswer();
					if(!"".equalsIgnoreCase(givenAnswersIds) && givenAnswersIds.contains(",")) {
						String[] commaSeperatedAnswersIds = givenAnswersIds.split(",");
						StringBuilder sb1 = new StringBuilder("SELECT GROUP_CONCAT(ma.answer_sequence SEPARATOR ',') AS answer_sequence");
						sb1.append(" FROM mcq_answer ma");
						sb1.append(" WHERE ma.mcq_answer_id IN (:commaSeperatedAnswersIds)");
						
						// List<String> newGivenAnswerSeqList = getJDBC().query(sb1.toString(), new Object[] { commaSeperatedAnswersIds }, new SingleColumnRowMapper<String>(String.class));
						
						NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJDBC());
						MapSqlParameterSource parameters = new MapSqlParameterSource();
						parameters.addValue("commaSeperatedAnswersIds", Arrays.asList(commaSeperatedAnswersIds));
						List<String> newGivenAnswerSeqList = namedParameterJdbcTemplate.query(sb1.toString(), parameters, new RowMapper<String>() {
							@Override
							public String mapRow(ResultSet rs, int rownumber) throws SQLException {
								String str = rs.getString("answer_sequence");
								return str;
							}
						});
						
						if (CollectionUtils.isNotEmpty(newGivenAnswerSeqList)) {
							newGivenAnswerSeq = newGivenAnswerSeqList.get(0);
						}
						
						int answerVal = 0;
						String answerValStr = "";
						if(newGivenAnswerSeq!=null) {
							if(newGivenAnswerSeq.contains(",")) {
								String[] arr = newGivenAnswerSeq.split(",");
								for(int ar=0; ar< arr.length; ar++) {
									String seqAlp = arr[ar];
									char answerChar = seqAlp.charAt(0);
									switch(answerChar) {
							         case 'A' :
							        	answerVal = 1;
							            break;
							         case 'B' :
							        	answerVal = 2;
								        break;
							         case 'C' :
							        	answerVal = 3;
									    break;
							         case 'D' :
							        	answerVal = 4;
									    break;
							         case 'E' :
							        	answerVal = 5;
							        	break;
							         case 'F' :
							        	answerVal = 6;
									    break;
							         default :
							        	answerVal = 0;
							      }
									answerValStr = answerValStr + "," + answerVal;
								}
								
							}
							
						}
						mcqList.get(a).setMultipleSequenceNumber(answerValStr.replaceFirst(",", ""));
					}
					
				}
			}*/

			return mcqList;
		}

		return null;
	}

	@Override
	public long saveMCQExamResult(MCQExamResult mcqExamResult) {

		String insertSql = "INSERT INTO mcq_exam_result (user_id, speciality, total_questions, unattempted_questions, attempted_questions, correct_answers, incorrect_answers,institute_id) VALUES (?,?,?,?,?,?,?,?)";
		//		return getJDBC().update(insertSql, mcqExamResult.getUserId(), mcqExamResult.getSpeciality(), mcqExamResult.getTotalQuestions(), mcqExamResult.getUnattemptedQuestions(), mcqExamResult.getAttemptedQuestions(), mcqExamResult.getCorrectAnswers(), mcqExamResult.getIncorrectAnswers());

		final PreparedStatementCreator psc = new PreparedStatementCreator() {
			@Override
			public PreparedStatement createPreparedStatement(final Connection connection) throws SQLException {
				final PreparedStatement ps = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS);
				ps.setLong(1, mcqExamResult.getUserId());
				ps.setString(2, mcqExamResult.getSpeciality());
				ps.setInt(3, mcqExamResult.getTotalQuestions());
				ps.setInt(4, mcqExamResult.getUnattemptedQuestions());
				ps.setInt(5, mcqExamResult.getAttemptedQuestions());
				ps.setInt(6, mcqExamResult.getCorrectAnswers());
				ps.setInt(7, mcqExamResult.getIncorrectAnswers());
				ps.setLong(8, mcqExamResult.getInstituteId());
				return ps;
			}
		};

		// The newly generated key will be saved in this object
		final KeyHolder holder = new GeneratedKeyHolder();

		getJDBC().update(psc, holder);

		final long newNameId = holder.getKey().longValue();
		return newNameId;
	}

	@Override
	public void saveMCQExamResultMap(Long examResultId, List<MCQAnswer> mcqAnswerMapList) {
		String insertSql = "INSERT INTO map_exam_result_mcq (exam_result_id, mcq_id, sequence_number, given_answer) VALUES (?,?,?,?)";

		getJDBC().batchUpdate(insertSql, new BatchPreparedStatementSetter() {
			@Override
			public void setValues(PreparedStatement ps, int i) throws SQLException {
				MCQAnswer mcqAnswer = mcqAnswerMapList.get(i);
				ps.setInt(1, Integer.parseInt(examResultId.toString()));
				ps.setInt(2, Integer.parseInt(mcqAnswer.getMcqId().toString()));
				ps.setInt(3, Integer.parseInt(mcqAnswer.getAnswerSequence()));
				ps.setInt(4, Integer.parseInt(mcqAnswer.getCorrectAnswer()));
			}

			@Override
			public int getBatchSize() {
				return mcqAnswerMapList.size();
			}
		});
	}

	@Override
	public List<MCQExamResult> getMCQPreviousExamResultDetails(long userId, int startCount, int itemPerPage, SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT DISTINCT");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()))) {
			sb.append(" (mer.exam_result_id), mer.speciality, mer.total_questions, mer.unattempted_questions, mer.attempted_questions, mer.correct_answers, mer.incorrect_answers,exam_date ");
			sb.append(" FROM mcq_exam_result mer JOIN map_exam_result_mcq merm JOIN mcq m ");
			sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id INNER JOIN map_institution_purchase mip ON (mbt.book_id=mip.artifact_id ) ");
			sb.append(" WHERE merm.exam_result_id = mer.exam_result_id AND merm.mcq_id = mbt.mcq_id AND m.display_status ='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" AND user_id = ? AND mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'  ");
			sb.append(" ORDER BY mer.exam_result_id DESC");
		}
		else {
		sb.append(" exam_result_id, speciality, total_questions, unattempted_questions, attempted_questions, correct_answers, incorrect_answers,exam_date ");
		sb.append(" FROM mcq_exam_result where user_id =? ORDER BY exam_result_id DESC");
		}
		if (itemPerPage != 0) {
			sb.append(" LIMIT " + (startCount) + "," + itemPerPage);
		}
		return getJDBC().query(sb.toString(), this, userId);
	}

	@Override
	public List<MCQExamResult> getExamResultCount(Long userId, SessionTrackingObject sto) {
		String customerType="";
		if (sto != null && sto.getUser() != null) {
			customerType = sto.getUser().getCustomerType();
		}
		StringBuilder sb = new StringBuilder("SELECT ");
		if (customerType != null && (customerType.equalsIgnoreCase(CustomerType.ENTPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORGANSPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.ORTHOPHARMA.toString()) ||customerType.equalsIgnoreCase(CustomerType.IMEDICINE.toString()) ||customerType.equalsIgnoreCase(CustomerType.OBGYNPHARMA.toString())||customerType.equalsIgnoreCase(CustomerType.GUIDERM.toString()) )) {
			sb.append(" DISTINCT(mer.exam_result_id), mer.speciality, mer.total_questions, mer.unattempted_questions, mer.attempted_questions, mer.correct_answers, mer.incorrect_answers,exam_date ");
			sb.append(" FROM mcq_exam_result mer JOIN map_exam_result_mcq merm JOIN mcq m ");
			sb.append(" INNER JOIN map_book_mcq mbt ON m.mcq_id = mbt.mcq_id INNER JOIN map_institution_purchase mip ON (mbt.book_id=mip.artifact_id ) ");
			sb.append(" WHERE merm.exam_result_id = mer.exam_result_id AND merm.mcq_id = mbt.mcq_id AND m.display_status ='"+Constants.DISPLAY_STATUS_ACTIVE+"' ");
			sb.append(" AND mip.institute_id="+ sto.getInstitutes().get(0).getInstituteId() +" AND user_id = ? AND mip.display_status='"+Constants.DISPLAY_STATUS_ACTIVE+"'  ");
			sb.append(" ORDER BY mer.exam_result_id ");
		}
		else {
		sb.append(" * from mcq_exam_result where user_id= ? ");
		return getJDBC().query(sb.toString(), new RowMapper<MCQExamResult>() {
		@Override
		public MCQExamResult mapRow(ResultSet rs, int rownumber) throws SQLException {
			MCQExamResult mcqResult = new MCQExamResult();
			mcqResult.setExamResultId(rs.getLong("exam_result_id"));
			mcqResult.setSpeciality(rs.getString("speciality"));
			mcqResult.setTotalQuestions(rs.getInt("total_questions"));
			mcqResult.setAttemptedQuestions(rs.getInt("attempted_questions"));
			mcqResult.setExamDate(rs.getString("exam_date"));
			return mcqResult;
			}
		}, userId);
	}
			return getJDBC().query(sb.toString(), this, userId);
		}
}