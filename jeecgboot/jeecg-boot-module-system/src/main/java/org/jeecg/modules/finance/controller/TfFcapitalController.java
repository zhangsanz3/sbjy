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
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfContractManagement;
import org.jeecg.modules.finance.entity.TfFcapital;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfFcapitalService;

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
 * @Description: 资金
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="资金")
@RestController
@RequestMapping("/finance/tfFcapital")
@Slf4j
public class TfFcapitalController extends JeecgController<TfFcapital, ITfFcapitalService> {
	@Autowired
	private ITfFcapitalService tfFcapitalService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFcapital
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "资金-分页列表查询")
	@ApiOperation(value="资金-分页列表查询", notes="资金-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFcapitalList")
	public Result<?> queryPageList(TfFcapital tfFcapital,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFcapital> queryWrapper = QueryGenerator.initQueryWrapper(tfFcapital, req.getParameterMap());
		
		Page<TfFcapital> page = new Page<TfFcapital>(pageNo, pageSize);
		queryWrapper.orderByDesc("tffc_company","tffc_fund_category","create_time");
		IPage<TfFcapital> pageList = tfFcapitalService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFcapital
	 * @return
	 */
	@AutoLog(value = "资金-添加")
	@ApiOperation(value="资金-添加", notes="资金-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFcapital tfFcapital) {
		tfFcapital.setCurrentYear(LocalDate.now().getYear()+"");
		String num = financeService.getNumX("ZJ",tfFcapital.getTffcCompany(),tfFcapital.getTffcProjectname(), StringUtil.getMoreOne(lastNum(tfFcapital.getTffcCompany())));
		tfFcapital.setTffcNum(num);
		String flowkey = financeService.companyShortName(tfFcapital.getTffcCompany())+ Constants.CAPITAL + tfFcapital.getTffcFundCategory();
//		String 	flowkey = financeService.getshortflowkey(tfFcapital.getTffcCompany(),Constants.CAPITAL) + tfFcapital.getTffcFundCategory();
		tfFcapital.setFlowkey(flowkey.toLowerCase());
		tfFcapitalService.save(tfFcapital);
		return Result.ok("添加成功！");
	}
	 private String lastNum(String companyId) {
		 Map m = tfFcapitalService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company){
		 QueryWrapper<TfFcapital> wapper = new QueryWrapper<>();
		 wapper.eq("tffc_company",company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 wapper.select("max(RIGHT(tffc_num, 6)) as num");
//		 wapper.select("max(tffc_num) as num");
		 return wapper;
	 }
	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfFcapital tfFcapital) {
		 tfFcapitalService.updateById(tfFcapital);
		 tfFcapital = tfFcapitalService.getById(tfFcapital.getId());
		 //出纳
		 financeService.addCashierTodo(tfFcapital.getTffcAmount(), tfFcapital.getBsncode(), tfFcapital.getTffcCompany(), tfFcapital.getTffcTitle(), tfFcapital.getTffcNum(),tfFcapital.getId());
		 //提醒
		 if(tfFcapital.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 financeService.tipmsg(tfFcapital.getId(),tfFcapital.getTffcNum(),tfFcapital.getTffcTitle(),tfFcapital.getCreateBy(),tfFcapital.getBsncode(),null);
		 }
		 return Result.ok("成功!");
	 }

	/**
	 *  编辑
	 *
	 * @param tfFcapital
	 * @return
	 */
	@AutoLog(value = "资金-编辑")
	@ApiOperation(value="资金-编辑", notes="资金-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFcapital tfFcapital) {
		String flowkey = financeService.companyShortName(tfFcapital.getTffcCompany())+ Constants.CAPITAL + tfFcapital.getTffcFundCategory();
		tfFcapital.setFlowkey(flowkey.toLowerCase());
		tfFcapitalService.updateById(tfFcapital);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "资金-通过id删除")
	@ApiOperation(value="资金-通过id删除", notes="资金-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFcapitalService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "资金-批量删除")
	@ApiOperation(value="资金-批量删除", notes="资金-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFcapitalService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}

	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfFcapital fcapital = tfFcapitalService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", fcapital.getTffcTitle());
		 map.put("projectname",fcapital.getTffcProjectname());//项目名称
		 map.put("company",fcapital.getTffcCompany());//公司名称
		 map.put("money",fcapital.getTffcAmount());//金额
		 return map;
	 }
	 public Object getConfirmDetail(HttpServletRequest req,String id) {
		 TfFcapital lf = tfFcapitalService.getById(id);
		 return lf;
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfFcapital lf = tfFcapitalService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfFcapitalService.saveOrUpdate(lf);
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
		 TfFcapital lf = tfFcapitalService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFcapitalService.saveOrUpdate(lf);
	 }

	 /**
	  * 审批完成
	  * @param id
	  */
//	 public void getApplyMapOver(String id) {
//		 TfFcapital lf = tfFcapitalService.getById(id);
//		 //记账
//		 String url = "/finance/tfApply/queryById?id="+id;//单据信息
//	 }

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "资金-通过id查询")
	@ApiOperation(value="资金-通过id查询", notes="资金-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFcapital tfFcapital = tfFcapitalService.getById(id);
		if(tfFcapital==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFcapital);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfFcapital
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFcapital tfFcapital) {
        return super.exportXls(request, tfFcapital, TfFcapital.class, "资金");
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
        return super.importExcel(request, response, TfFcapital.class);
    }

}
