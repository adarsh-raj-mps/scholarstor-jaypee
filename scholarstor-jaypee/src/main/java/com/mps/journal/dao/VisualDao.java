package com.mps.journal.dao;

import java.util.List;
import com.mps.journal.model.VisualAbstract;

public interface VisualDao {
    List<VisualAbstract> getVisualAbstractByArticleId(Long articleId);
}
