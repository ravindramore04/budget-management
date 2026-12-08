package struts.adminpanel;

import login.SessionUtils;
import org.apache.struts.action.Action;
import org.apache.struts.action.ActionForm;
import org.apache.struts.action.ActionForward;
import org.apache.struts.action.ActionMapping;
import org.apache.struts.action.DynaActionForm;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Vector;

import struts.common.CVDal;
import struts.common.ErrorHandler;

public class showBudgetRequisitionHandler extends Action
{
    private static final String Success = "success";
    public static final String GLOBAL_FORWARD_failure = "failure";

    public ActionForward execute(ActionMapping mapping, ActionForm form,
                                 HttpServletRequest request,
                                 HttpServletResponse response)
            throws RuntimeException, Exception
    {
        HttpSession session = request.getSession(true);
        ErrorHandler eh = new ErrorHandler();

        try{
            HashMap hmUser = (HashMap)session.getAttribute("user");
            String dbName = (String)hmUser.get("DBnm");
            CVDal cvdal = new CVDal(dbName);
            Vector values = new Vector();
            HashMap hmHead = new HashMap();
            HashMap hmDepartment = new HashMap();

            if(SessionUtils.isAccountUser(session)){
                cvdal.setSQL("openAllHead", values);
            }else{
                values.addElement(SessionUtils.getDepartmentId(session));
                cvdal.setSQL("openAllHeadDept", values);
            }

            Vector heads = (Vector)cvdal.executeQuery();
            if(heads != null){
                for(int index = 0; index < heads.size(); index++){
                    hmHead.put("" + index, heads.elementAt(index));
                }
            }

            values.clear();
            cvdal.setSQL("openAllDepartment", values);
            Vector departments = (Vector)cvdal.executeQuery();
            if(departments != null){
                for(int index = 0; index < departments.size(); index++){
                    hmDepartment.put("" + index, departments.elementAt(index));
                }
            }

            DynaActionForm daf = (DynaActionForm)form;
            String requisitionId = daf == null ? "0" : (String)daf.get("id");
            String operation = daf == null ? "1" : (String)daf.get("opr");
            HashMap requisitionData = new HashMap();

            if("2".equals(operation) && requisitionId != null && requisitionId.length() > 0){
                values.clear();
                values.addElement(requisitionId);
                cvdal.setSQL("openBudgetRequisitionWithId", values);
                Vector requisitions = (Vector)cvdal.executeQuery();
                if(requisitions != null && requisitions.size() > 0){
                    requisitionData = (HashMap)requisitions.elementAt(0);
                    if(!SessionUtils.isAccountUser(session)
                            && !SessionUtils.getDepartmentId(session).equals(requisitionData.get("strDepartmentId"))){
                        throw new IllegalArgumentException("Requisition belongs to another department");
                    }
                }else{
                    throw new IllegalArgumentException("Requisition is not editable or does not exist");
                }
            }

            request.setAttribute("data", requisitionData);
            request.setAttribute("head", hmHead);
            request.setAttribute("ghead", hmDepartment);
            request.setAttribute("deptId", SessionUtils.getDepartmentId(session));
            return mapping.findForward(Success);
        }catch(Exception e){
            e.printStackTrace();
            String err = eh.getError("147420");
            HashMap hmErr = new HashMap();
            hmErr.put("no", "147420");
            hmErr.put("Source", "showBudgetRequisitionHandler");
            hmErr.put("err", err);
            hmErr.put("nxtpg", "AllBudgetAllocation.do");
            request.setAttribute("err", hmErr);
            request.setAttribute("eDetail", e);
            return mapping.findForward(GLOBAL_FORWARD_failure);
        }
    }
}
