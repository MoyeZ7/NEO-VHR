package com.neovhr.security.permission;

import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.parser.JsqlParserSupport;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

public class DataPermissionInterceptor extends JsqlParserSupport implements InnerInterceptor {

  @Override
  public void beforeQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds, ResultHandler resultHandler, BoundSql boundSql) {
    String sqlSegment = DataPermissionContext.get();
    if (StringUtils.isBlank(sqlSegment)) {
      return;
    }
    PluginUtils.MPBoundSql mpBs = PluginUtils.mpBoundSql(boundSql);
    mpBs.sql(parserSingle(mpBs.sql(), ms.getId()));
  }

  @Override
  protected void processSelect(Select select, int index, String sql, Object obj) {
    String sqlSegment = DataPermissionContext.get();
    if (StringUtils.isBlank(sqlSegment)) {
      return;
    }
    try {
      if (select instanceof PlainSelect plainSelect) {
        buildPlainSelect(plainSelect, sqlSegment);
      } else if (select.getSelectBody() instanceof PlainSelect plainSelect) {
        buildPlainSelect(plainSelect, sqlSegment);
      }
    } catch (Exception e) {
      throw new RuntimeException("Data permission sql parse error", e);
    }
  }

  private void buildPlainSelect(PlainSelect plainSelect, String sqlSegment) throws Exception {
    Expression dataPermissionExpression = CCJSqlParserUtil.parseCondExpression(sqlSegment);
    Expression where = plainSelect.getWhere();
    if (where == null) {
      plainSelect.setWhere(dataPermissionExpression);
    } else {
      plainSelect.setWhere(new AndExpression(where, dataPermissionExpression));
    }
  }
}
