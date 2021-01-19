package org.jeecg.modules.finance.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.finance.entity.TfGroupbankmsg;
import org.jeecg.modules.finance.entity.TfLoan;
import org.jeecg.modules.finance.service.ITfGroupbankmsgService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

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

 /**
 * @Description: 集团公司账户信息
 * @Author: jeecg-boot
 * @Date:   2020-07-03
 * @Version: V1.0
 */
@Api(tags="集团公司账户信息")
@RestController
@RequestMapping("/finance/tfGroupbankmsg")
@Slf4j
public class TfGroupbankmsgController extends JeecgController<TfGroupbankmsg, ITfGroupbankmsgService> {
	@Autowired
	private ITfGroupbankmsgService tfGroupbankmsgService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfGroupbankmsg
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "集团公司账户信息-分页列表查询")
	@ApiOperation(value="集团公司账户信息-分页列表查询", notes="集团公司账户信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfGroupbankmsg tfGroupbankmsg,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfGroupbankmsg> queryWrapper = QueryGenerator.initQueryWrapper(tfGroupbankmsg, req.getParameterMap());
		Page<TfGroupbankmsg> page = new Page<TfGroupbankmsg>(pageNo, pageSize);
		IPage<TfGroupbankmsg> pageList = tfGroupbankmsgService.page(page, queryWrapper);
		return Result.ok(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param tfGroupbankmsg
	 * @return
	 */
	@AutoLog(value = "集团公司账户信息-添加")
	@ApiOperation(value="集团公司账户信息-添加", notes="集团公司账户信息-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfGroupbankmsg tfGroupbankmsg) {
		tfGroupbankmsgService.save(tfGroupbankmsg);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfGroupbankmsg
	 * @return
	 */
	@AutoLog(value = "集团公司账户信息-编辑")
	@ApiOperation(value="集团公司账户信息-编辑", notes="集团公司账户信息-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfGroupbankmsg tfGroupbankmsg) {
		tfGroupbankmsgService.updateById(tfGroupbankmsg);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "集团公司账户信息-通过id删除")
	@ApiOperation(value="集团公司账户信息-通过id删除", notes="集团公司账户信息-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfGroupbankmsgService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "集团公司账户信息-批量删除")
	@ApiOperation(value="集团公司账户信息-批量删除", notes="集团公司账户信息-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfGroupbankmsgService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "集团公司账户信息-通过id查询")
	@ApiOperation(value="集团公司账户信息-通过id查询", notes="集团公司账户信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfGroupbankmsg tfGroupbankmsg = tfGroupbankmsgService.getById(id);
		if(tfGroupbankmsg==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfGroupbankmsg);
	}

	 /**
	  *
	  * @return
	  */
	 @AutoLog(value = "集团公司账户信息-通过depid查询")
	 @ApiOperation(value="集团公司账户信息-通过depid查询", notes="集团公司账户信息-通过depid查询")
	 @GetMapping(value = "/getall")
	 public Result<?> getall() {
		 List<TfGroupbankmsg> tfGroupbankmsg = tfGroupbankmsgService.list();
		 Map<String,Map<String,List<String>>> map = new HashMap<>();
		 for (TfGroupbankmsg gp: tfGroupbankmsg) {
			 String company = gp.getTfgCompany();
			 Map<String,List<String>> smap = map.get(company);
			 if(smap == null){
				 smap = new HashMap();
			 }
			 String bankname = gp.getTfgBank();
			 if(StringUtil.isEmpty(bankname)){
				 continue;
			 }
			 List<String> banknums = smap.get(bankname);
			 if(banknums == null){
				 banknums = new ArrayList<>();
			 }
			 if(StringUtil.isEmpty(gp.getTfgBanknum())){
				 continue;
			 }
			 banknums.add(gp.getTfgBanknum());
			 smap.put(bankname,banknums);
			 map.put(company,smap);
		 }
		 return Result.ok(map);
	 }



    /**
    * 导出excel
    *
    * @param request
    * @param tfGroupbankmsg
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfGroupbankmsg tfGroupbankmsg) {
        return super.exportXls(request, tfGroupbankmsg, TfGroupbankmsg.class, "集团公司账户信息");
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
        return super.importExcel(request, response, TfGroupbankmsg.class);
    }


}
