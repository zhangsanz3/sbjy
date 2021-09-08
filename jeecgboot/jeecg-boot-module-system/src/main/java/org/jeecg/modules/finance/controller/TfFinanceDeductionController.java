package org.jeecg.modules.finance.controller;

import java.math.BigDecimal;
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
import org.jeecg.modules.finance.entity.*;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfFinanceDeductionService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.finance.service.ITfStandingBookService;
import org.jeecg.modules.position.service.IFlowPositionUserService;
import org.jeecg.modules.system.util.BigDecimalUtil;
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
 * @Description: 扣款单
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="扣款单")
@RestController
@RequestMapping("/finance/tfFinanceDeduction")
@Slf4j
public class TfFinanceDeductionController extends JeecgController<TfFinanceDeduction, ITfFinanceDeductionService> {
	@Autowired
	private ITfFinanceDeductionService tfFinanceDeductionService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	 /**
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceDeduction
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "扣款单-分页列表查询")
	@ApiOperation(value="扣款单-分页列表查询", notes="扣款单-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceDeductionList")
	public Result<?> queryPageList(TfFinanceDeduction tfFinanceDeduction,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceDeduction> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceDeduction, req.getParameterMap());
		
		Page<TfFinanceDeduction> page = new Page<TfFinanceDeduction>(pageNo, pageSize);
		queryWrapper.orderByDesc("tffd_company","create_time");
		IPage<TfFinanceDeduction> pageList = tfFinanceDeductionService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceDeduction
	 * @return
	 */
	@AutoLog(value = "扣款单-添加")
	@ApiOperation(value="扣款单-添加", notes="扣款单-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceDeduction tfFinanceDeduction) {
		tfFinanceDeduction.setCurrentYear(LocalDate.now().getYear()+"");
		String num = financeService.getNumX("KK",tfFinanceDeduction.getTffdCompany(), tfFinanceDeduction.getTffdPname(), StringUtil.getMoreOne(lastNum(tfFinanceDeduction.getTffdCompany())));
		tfFinanceDeduction.setTffcNum(num);
		tfFinanceDeduction.setFlowkey((financeService.companyShortName(tfFinanceDeduction.getTffdCompany())+Constants.DEDUCTION).toLowerCase());
		tfFinanceDeduction.setCodekey(getcodekey(tfFinanceDeduction));
		tfFinanceDeductionService.save(tfFinanceDeduction);
		if(Constants.IS_TEST){
			test(tfFinanceDeduction);
		}
		return Result.ok("添加成功！");
	}

	 private void test(TfFinanceDeduction lf) {
		lf.setFlowstatus(Constants.FLOWABLE_PASS);
		 tfFinanceDeductionService.updateById(lf);
		 updatestatus(lf);
	 }

	 /**
	  * 获取合同的flowkey
	  * @param tfFinanceDeduction
	  * @return
	  */
	 private String getcodekey(TfFinanceDeduction tfFinanceDeduction) {
		 TfContract contract = financeService.getContractByNum(tfFinanceDeduction.getTffdCnum());
		 if(contract == null){
		 	return null;
		 }
		 return contract.getFlowkey();
	 }


	 private String lastNum(String companyId) {
		 Map m = tfFinanceDeductionService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company){
		 QueryWrapper<TfFinanceDeduction> wapper = new QueryWrapper<>();
		 wapper.eq("tffd_company",company);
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
	 public Result<?> updatestatus(TfFinanceDeduction tfFinanceDeduction) {
		 tfFinanceDeductionService.updateById(tfFinanceDeduction);
		 //入合同台账
		 tfFinanceDeduction = tfFinanceDeductionService.getById(tfFinanceDeduction.getId());
		 //出纳
		 financeService.addCashierTodo(tfFinanceDeduction.getTffdAmount(), tfFinanceDeduction.getBsncode(), tfFinanceDeduction.getTffdCompany(), tfFinanceDeduction.getTffcTitle(), tfFinanceDeduction.getTffcNum(),tfFinanceDeduction.getId());
		 //提醒
		 if(tfFinanceDeduction.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 financeService.tipmsg(tfFinanceDeduction.getId(),tfFinanceDeduction.getTffcNum(),tfFinanceDeduction.getTffcTitle(),tfFinanceDeduction.getCreateBy(),tfFinanceDeduction.getBsncode(),null);
			 addbook(tfFinanceDeduction);
		 }
		 return Result.ok("成功!");
	 }

	/**
	 *  编辑
	 *
	 * @param tfFinanceDeduction
	 * @return
	 */
	@AutoLog(value = "扣款单-编辑")
	@ApiOperation(value="扣款单-编辑", notes="扣款单-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceDeduction tfFinanceDeduction) {
		tfFinanceDeduction.setFlowkey((financeService.companyShortName(tfFinanceDeduction.getTffdCompany())+Constants.DEDUCTION).toLowerCase());
		tfFinanceDeductionService.updateById(tfFinanceDeduction);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "扣款单-通过id删除")
	@ApiOperation(value="扣款单-通过id删除", notes="扣款单-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceDeductionService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "扣款单-批量删除")
	@ApiOperation(value="扣款单-批量删除", notes="扣款单-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceDeductionService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "扣款单-通过id查询")
	@ApiOperation(value="扣款单-通过id查询", notes="扣款单-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceDeduction tfFinanceDeduction = tfFinanceDeductionService.getById(id);
		if(tfFinanceDeduction==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceDeduction);
	}


	 /**
	  *
	  * @param req
	  * @return
	  */
	 public Map<String,Object> getApplyMapStart(HttpServletRequest req) {
		 Map<String, Object> map = new HashMap<String, Object>();
		 String company = req.getParameter("company");
		 List<Map<String,Object>> maps  = flowPositionUserService.queryFlowUsers(company);
		 for (Map<String, Object> map2 : maps) {
			 map.put((String)map2.get("roleCode"), map2.get("userName"));
		 }
		 String id = req.getParameter("id");
		 TfFinanceDeduction tfFinanceDeduction = tfFinanceDeductionService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", tfFinanceDeduction.getTffcTitle());
		 map.put("projectname",tfFinanceDeduction.getTffdPname());//项目名称
		 map.put("company",company);//公司名称
		 return map;
	 }
	 public Object getConfirmDetail(HttpServletRequest req,String id) {
		 TfFinanceDeduction tfFinanceDeduction = tfFinanceDeductionService.getById(id);
		 return tfFinanceDeduction;
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfFinanceDeduction lf = tfFinanceDeductionService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfFinanceDeductionService.saveOrUpdate(lf);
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
		 TfFinanceDeduction lf = tfFinanceDeductionService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFinanceDeductionService.saveOrUpdate(lf);
	 }

	 /**
	  * 审批完成
	  */
//	 public void getApplyMapOver(String id) {
//		 TfFinanceDeduction lf = tfFinanceDeductionService.getById(id);
//		 //入合同台账
//		 addbook(lf);
//		 String url = "/finance/tfApply/queryById?id="+id;//单据信息
//	 }

	 private void addbook(TfFinanceDeduction lf){
		 //入合同台账
		 String contractnum = lf.getTffdCnum();
		 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
		 wrapper.eq("tfsb_cnum",contractnum);
		 TfStandingBook book = tfStandingBookService.getOne(wrapper);
		 //计算扣款金额
		 book.setTfsbDamount(BigDecimalUtil.safeAdd(BigDecimal.ZERO,lf.getTffdAmount(),book.getTfsbDamount()));
		 tfStandingBookService.updateById(book);
	 }


	 /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceDeduction
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceDeduction tfFinanceDeduction) {
        return super.exportXls(request, tfFinanceDeduction, TfFinanceDeduction.class, "扣款单");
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
        return super.importExcel(request, response, TfFinanceDeduction.class);
    }

}
