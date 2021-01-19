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
import org.jeecg.modules.finance.entity.TfProject;
import org.jeecg.modules.finance.service.ITfProjectService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.system.util.Constants;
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
 * @Description: 项目
 * @Author: jeecg-boot
 * @Date:   2020-05-31
 * @Version: V1.0
 */
@Api(tags="项目")
@RestController
@RequestMapping("/finance/tfProject")
@Slf4j
public class TfProjectController extends JeecgController<TfProject, ITfProjectService> {
	@Autowired
	private ITfProjectService tfProjectService;
	
	/**
	 * 分页列表查询
	 *
	 * @param tfProject
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "项目-分页列表查询")
	@ApiOperation(value="项目-分页列表查询", notes="项目-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(TfProject tfProject,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<TfProject> queryWrapper = QueryGenerator.initQueryWrapper(tfProject, req.getParameterMap());
		Page<TfProject> page = new Page<TfProject>(pageNo, pageSize);
		IPage<TfProject> pageList = tfProjectService.page(page, queryWrapper);
		return Result.ok(pageList);
	}


	 /**
	  *
	  * @param companyId
	  * @return
	  */
	 @ApiOperation(value="id", notes="依据公司获取项目")
	 @GetMapping(value = "getCompanyProjects")
	 public Result<?> getOneBugdet(@RequestParam(name="id", required=true) String companyId){
	 	 List<Map<String,String>> reslist = new ArrayList<>();
		 Map<String,Object> columnMap = new HashMap<String,Object>();
		 columnMap.put("tfp_company",companyId);
		 Collection<TfProject> list = tfProjectService.listByMap(columnMap);
		 for (TfProject project : list) {
			 Map<String,String> map = new HashMap<String,String>();
			 map.put("value",project.getId());
			 map.put("text",project.getTfpName());
			 reslist.add(map);
		 }
		 return Result.ok(reslist);
	 }



	 /**
	 *   添加
	 *
	 * @param tfProject
	 * @return
	 */
	@AutoLog(value = "项目-添加")
	@ApiOperation(value="项目-添加", notes="项目-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody TfProject tfProject) {
		tfProjectService.save(tfProject);
		return Result.ok("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param tfProject
	 * @return
	 */
	@AutoLog(value = "项目-编辑")
	@ApiOperation(value="项目-编辑", notes="项目-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody TfProject tfProject) {
		tfProjectService.updateById(tfProject);
		return Result.ok("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "项目-通过id删除")
	@ApiOperation(value="项目-通过id删除", notes="项目-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		tfProjectService.removeById(id);
		return Result.ok("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "项目-批量删除")
	@ApiOperation(value="项目-批量删除", notes="项目-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		if(Constants.DELAPI_CLOSE){
			return Result.ok("接口已关闭，禁止删除!");
		}
		this.tfProjectService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.ok("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "项目-通过id查询")
	@ApiOperation(value="项目-通过id查询", notes="项目-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		TfProject tfProject = tfProjectService.getById(id);
		if(tfProject==null) {
			return Result.error("未找到对应数据");
		}
		return Result.ok(tfProject);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param tfProject
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, TfProject tfProject) {
        return super.exportXls(request, tfProject, TfProject.class, "项目");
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
        return super.importExcel(request, response, TfProject.class);
    }

}
