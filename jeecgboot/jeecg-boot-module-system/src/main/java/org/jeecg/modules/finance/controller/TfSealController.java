package org.jeecg.modules.finance.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.json.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfReimbursement;
import org.jeecg.modules.finance.entity.TfSeal;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfSealService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.Constants;
import org.jeecg.modules.system.util.StringUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;

 /**
 * @Description: 用印申请
 * @Author: jeecg-boot
 * @Date:   2020-06-04
 * @Version: V1.0
 */
@Api(tags="用印申请")
@RestController
@RequestMapping("/finance/tfSeal")
@Slf4j
public class TfSealController extends JeecgController<TfSeal, ITfSealService> {
	@Autowired
	private ITfSealService tfSealService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	/**
	 * 分页列表查询
	 *
	 * @param tfSeal
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "用印申请-分页列表查询")
	@ApiOperation(value="用印申请-分页列表查询", notes="用印申请-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfSealList")
	public Result<?> queryPageList(TfSeal tfSeal,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfSeal> queryWrapper = QueryGenerator.initQueryWrapper(tfSeal, req.getParameterMap());
		
		Page<TfSeal> page = new Page<TfSeal>(pageNo, pageSize);
		queryWrapper.orderByDesc("tfs_company","create_time");
		IPage<TfSeal> pageList = tfSealService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfSeal
	 * @return
	 */
	@AutoLog(value = "用印申请-添加")
	@ApiOperation(value="用印申请-添加", notes="用印申请-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfSeal tfSeal) {
		tfSeal.setTfsNum(getNum(tfSeal));
		tfSealService.save(tfSeal);
		return Result.ok("添加成功！");
	}


	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfSeal lf) {
		 tfSealService.updateById(lf);
		 lf = tfSealService.getById(lf.getId());
		 //提醒
		 financeService.tipmsg(lf.getId(),lf.getTfsNum(),lf.getTfsTitle(),lf.getCreateBy(),lf.getBsncode(),null);
		 return Result.ok("成功!");
	 }


	 /**
	 *  编辑
	 *
	 * @param tfSeal
	 * @return
	 */
	@AutoLog(value = "用印申请-编辑")
	@ApiOperation(value="用印申请-编辑", notes="用印申请-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfSeal tfSeal) {
		tfSealService.updateById(tfSeal);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用印申请-通过id删除")
	@ApiOperation(value="用印申请-通过id删除", notes="用印申请-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		tfSealService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "用印申请-批量删除")
	@ApiOperation(value="用印申请-批量删除", notes="用印申请-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.tfSealService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "用印申请-通过id查询")
	@ApiOperation(value="用印申请-通过id查询", notes="用印申请-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfSeal tfSeal = tfSealService.getById(id);
		if(tfSeal==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfSeal);
	}

	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfSeal tfSeal = tfSealService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", tfSeal.getTfsTitle());
		 map.put("projectname","");//项目名称
		 map.put("company",tfSeal.getTfsCompany());//公司名称
		 return map;
	 }
	 public Object getConfirmDetail(HttpServletRequest req,String id) {
		 TfSeal lf = tfSealService.getById(id);
		 return lf;
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfSeal lf = tfSealService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfSealService.saveOrUpdate(lf);
		 System.out.println("===================leaveflow====callback======================");
		 return Result.ok();
	 }

	 /**
	  * 审批前
	  * @param req
	  * @param data
	  * @param id
	  * @param entity
	  */
	 public void getApplyMapAfter(HttpServletRequest req, net.sf.json.JSONObject data, String id, String entity) {
		 String flowid = (String) data.get("flowid");
		 String status = (String) data.get("status");
		 TfSeal lf = tfSealService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfSealService.saveOrUpdate(lf);
	 }

	 /**
	  * 审批完成
	  * @param id
	  */
//	 public void getApplyMapOver(String id) {
//		 TfSeal lf = tfSealService.getById(id);
//		 String url = "/finance/tfSeal/queryById?id="+id;//单据信息
//	 }




	 /**
    * 导出excel
    *
    * @param request
    * @param tfSeal
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfSeal tfSeal) {
        return super.exportXls(request, tfSeal, TfSeal.class, "用印申请");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, TfSeal.class);
    }

	 private String getNum(TfSeal tfSeal) {
		 return financeService.companyShortName(tfSeal.getTfsCompany()) + "-YY-" + DateUtils.getYear() + "-" +StringUtil.getMoreOne(lastNum(tfSeal.getTfsCompany()));
	 }

	 private String lastNum(String companyId) {
		 Map m = tfSealService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company) {
		 QueryWrapper<TfSeal> wapper = new QueryWrapper<>();
		 wapper.eq("tfs_company", company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tfs_num, 6)) as num");
//		 wapper.select("max(tfs_num) as num");
		 return wapper;
	 }
}
