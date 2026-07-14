package com.mps.journal.dao.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.mps.common.dao.impl.GenericDaoImpl;
import com.mps.journal.dao.VisualDao;
import com.mps.journal.model.VisualAbstract;


@Repository("visualDao")
public class VisualDaoImpl extends GenericDaoImpl<VisualAbstract, Long> implements VisualDao,RowMapper<VisualAbstract>{

	  public VisualDaoImpl() {
	        super(VisualAbstract.class);  
	    }
	  
    @Override
    public List<VisualAbstract> getVisualAbstractByArticleId(Long articleId) throws DataAccessException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT vi.visu_info_id, vi.publisher_id, vi.visu_info_type_id, rvi.visu_info_type, ");
        sql.append("vi.ext_generic_id, vi.title, vi.filename, vi.filesize, vi.seq_no, vi.display_status ");
        sql.append("FROM visu_info vi ");
        sql.append("JOIN ref_visu_info_type rvi ON vi.visu_info_type_id = rvi.visu_info_type_id ");
        sql.append("WHERE vi.ext_generic_id = ? ");
        sql.append("AND vi.display_status = '1' ");
        sql.append("ORDER BY vi.seq_no");
        return getJDBC().query(sql.toString(), this, articleId);

    }
    
    

	@Override
	public String getTableName() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getPrimaryKey() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getFields() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getAllFields() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public VisualAbstract mapRow(ResultSet rs, int rowNum) throws SQLException {
	    VisualAbstract va = new VisualAbstract();
	    va.setFileOriginalName(rs.getString("filename"));
	    va.setTitle(rs.getString("title"));
	    va.setFileSize(rs.getInt("filesize"));
	    return va;
	}
}
