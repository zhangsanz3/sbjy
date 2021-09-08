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
import org.apache.poi.ss.formula.functions.T;
import org.apache.tomcat.jni.Local;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfApply;
import org.jeecg.modules.finance.entity.TfFcapital;
import org.jeecg.modules.finance.entity.TfFinanceCollection;
import org.jeecg.modules.finance.entity.TfStandingBook;
import org.jeecg.modules.finance.service.IFinanceService;
import org.jeecg.modules.finance.service.ITfFinanceCollectionService;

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
 * @Description: 收票管理
 * @Author: jeecg-boot
 * @Date:   2020-06-14
 * @Version: V1.0
 */
@Api(tags="收票管理")
@RestController
@RequestMapping("/finance/tfFinanceCollection")
@Slf4j
public class TfFinanceCollectionController extends JeecgController<TfFinanceCollection, ITfFinanceCollectionService> {
	@Autowired
	private ITfFinanceCollectionService tfFinanceCollectionService;
	 @Autowired
	 private IFinanceService financeService;
	 @Autowired
	 private IFlowPositionUserService flowPositionUserService;
	 @Autowired
	 private ITfStandingBookService tfStandingBookService;
	/**
	 * 分页列表查询
	 *
	 * @param tfFinanceCollection
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "收票管理-分页列表查询")
	@ApiOperation(value="收票管理-分页列表查询", notes="收票管理-分页列表查询")
	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "finance/TfFinanceCollectionList")
	public Result<?> queryPageList(TfFinanceCollection tfFinanceCollection,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfFinanceCollection> queryWrapper = QueryGenerator.initQueryWrapper(tfFinanceCollection, req.getParameterMap());
		
		Page<TfFinanceCollection> page = new Page<TfFinanceCollection>(pageNo, pageSize);
		queryWrapper.orderByDesc("tffc_company","create_time");
		IPage<TfFinanceCollection> pageList = tfFinanceCollectionService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfFinanceCollection
	 * @return
	 */
	@AutoLog(value = "收票管理-添加")
	@ApiOperation(value="收票管理-添加", notes="收票管理-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfFinanceCollection tfFinanceCollection) {
		tfFinanceCollection.setCurrentYear(LocalDate.now().getYear()+"");
		tfFinanceCollection.setTffcnum(financeService.getNumX(Constants.SP,tfFinanceCollection.getTffcCompany(),tfFinanceCollection.getTffcPname(), StringUtil.getMoreOne(lastNum(tfFinanceCollection.getTffcCompany()))));
		tfFinanceCollection.setFlowkey(financeService.getshortflowkey(tfFinanceCollection.getTffcCompany(),Constants.TICKETCOLLECTION));
		tfFinanceCollectionService.save(tfFinanceCollection);
		if(Constants.IS_TEST){
			test(tfFinanceCollection);
		}
		return Result.ok("添加成功！");
	}

	 private void test(TfFinanceCollection tfFinanceCollection) {
		 tfFinanceCollection.setFlowstatus("2");
		 tfFinanceCollectionService.updateById(tfFinanceCollection);
		 updatestatus(tfFinanceCollection);
	 }

	 private String lastNum(String companyId) {
		 Map m = tfFinanceCollectionService.getMap(getnumwapper(companyId));
		 if(m==null) {
			 return "0";
		 }else {
			 return (String)m.get("num");
		 }
	 }

	 private QueryWrapper getnumwapper(String company){
		 QueryWrapper<TfFinanceCollection> wapper = new QueryWrapper<>();
		 wapper.eq("tffc_company",company);
		 wapper.eq("current_year", LocalDate.now().getYear());
		 
		 wapper.select("max(RIGHT(tffcnum, 6)) as num");
//		 wapper.select("max(tffcnum) as num");
		 return wapper;
	 }
	 /**
	  *  流程处理
	  *
	  * @return
	  */
	 public Result<?> updatestatus(TfFinanceCollection tfFinanceCollection) {
		 tfFinanceCollectionService.updateById(tfFinanceCollection);
		 tfFinanceCollection = tfFinanceCollectionService.getById(tfFinanceCollection.getId());
		 //出纳
//		 financeService.addCashierTodo(tfFinanceCollection.getTffcTax(), tfFinanceCollection.getBsncode(), tfFinanceCollection.getTffcCompany(), tfFinanceCollection.getTffcTitle(), tfFinanceCollection.getTffcnum(),tfFinanceCollection.getId());
		 //提醒
		 if(tfFinanceCollection.getFlowstatus().equals(Constants.FLOWABLE_PASS)){
			 financeService.tipmsg(tfFinanceCollection.getId(),tfFinanceCollection.getTffcnum(),tfFinanceCollection.getTffcTitle(),tfFinanceCollection.getCreateBy(),tfFinanceCollection.getBsncode(),null);
			 addbook(tfFinanceCollection);
		 }
		 return Result.ok("成功!");
	 }

	/**
	 *  编辑
	 *
	 * @param tfFinanceCollection
	 * @return
	 */
	@AutoLog(value = "收票管理-编辑")
	@ApiOperation(value="收票管理-编辑", notes="收票管理-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfFinanceCollection tfFinanceCollection) {
		tfFinanceCollectionService.updateById(tfFinanceCollection);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "收票管理-通过id删除")
	@ApiOperation(value="收票管理-通过id删除", notes="收票管理-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfFinanceCollectionService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "收票管理-批量删除")
	@ApiOperation(value="收票管理-批量删除", notes="收票管理-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfFinanceCollectionService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "收票管理-通过id查询")
	@ApiOperation(value="收票管理-通过id查询", notes="收票管理-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfFinanceCollection tfFinanceCollection = tfFinanceCollectionService.getById(id);
		if(tfFinanceCollection==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfFinanceCollection);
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
		 TfFinanceCollection tfFinanceCollection = tfFinanceCollectionService.getById(id);
		 map.put("gbmfzr", financeService.getgbmfzr(null));
		 map.put("headline", tfFinanceCollection.getTffcTitle());
		 map.put("projectname",tfFinanceCollection.getTffcPname());//项目名称
		 map.put("company",tfFinanceCollection.getTffcCompany());//公司名称
		 map.put("money",tfFinanceCollection.getTffcInvoiceamount());//发票金额
		 return map;
	 }
	 public Object getConfirmDetail(HttpServletRequest req,String id) {
		 TfFinanceCollection tfFinanceCollection = tfFinanceCollectionService.getById(id);
		 return tfFinanceCollection;
	 }
	 public Result<?> callback(HttpServletRequest req,String id) {
		 TfFinanceCollection lf = tfFinanceCollectionService.getById(id);
		 lf.setFlowstatus(Constants.FLOWABLE_CALLBACK);
		 tfFinanceCollectionService.saveOrUpdate(lf);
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
		 TfFinanceCollection lf = tfFinanceCollectionService.getById(id);
		 lf.setFlowid(flowid);
		 lf.setFlowstatus(status);
		 tfFinanceCollectionService.saveOrUpdate(lf);
	 }

	 /**
	  * 审批完成
	  */
//	 public void getApplyMapOver(String id) {
//		TfFinanceCollection lf = tfFinanceCollectionService.getById(id);
//		//入合同台账
//		addbook(lf);
//		String url = "/finance/tfApply/queryById?id="+id;//单据信息
//	 }

	 private void addbook(TfFinanceCollection lf){
		 //入合同台账
		 String contractnum = lf.getTffcContract();
		 QueryWrapper<TfStandingBook> wrapper = new QueryWrapper<TfStandingBook>();
		 wrapper.eq("tfsb_cnum",contractnum);
		 TfStandingBook book = tfStandingBookService.getOne(wrapper);
		 // 发票含税金额
		 book.setTfsbInvoicein(BigDecimalUtil.safeAdd(BigDecimal.ZERO,lf.getTffcInvoiceamount(),book.getTfsbInvoicein()));
		 //不含税价
		 book.setTfsbInvoiceun(BigDecimalUtil.safeAdd(BigDecimal.ZERO,lf.getTffcUntax(),book.getTfsbInvoiceun()));
		 //计算进项税额
		 book.setTfsbInvoicetax(BigDecimalUtil.safeAdd(BigDecimal.ZERO,lf.getTffcTax(),book.getTfsbInvoicetax()));
		 tfStandingBookService.updateById(book);
	 }


    /**
    * 导出excel
    *
    * @param request
    * @param tfFinanceCollection
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfFinanceCollection tfFinanceCollection) {
        return super.exportXls(request, tfFinanceCollection, TfFinanceCollection.class, "收票管理");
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
        return super.importExcel(request, response, TfFinanceCollection.class);
    }

}
