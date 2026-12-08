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

public class DeleteBudgetRequisitionHandler extends Action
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
            if(hmUser == null){
                throw new IllegalStateException("User session is not available");
            }

            DynaActionForm daf = (DynaActionForm)form;
            String requisitionId = daf == null ? null : (String)daf.get("id");
            if(requisitionId == null || requisitionId.length() == 0){
                throw new IllegalArgumentException("Requisition ID is required");
            }

            CVDal cvdal = new CVDal((String)hmUser.get("DBnm"));
            Vector ownershipValues = new Vector();
            ownershipValues.addElement(requisitionId);
            cvdal.setSQL("openBudgetRequisitionWithId", ownershipValues);
            Vector requisitions = (Vector)cvdal.executeQuery();

            if(requisitions == null || requisitions.size() == 0){
                throw new IllegalArgumentException("Requisition is not pending or does not exist");
            }

            HashMap requisition = (HashMap)requisitions.elementAt(0);
            if(!SessionUtils.isAccountUser(session)
                    && !SessionUtils.getDepartmentId(session).equals(requisition.get("strDepartmentId"))){
                throw new IllegalArgumentException("Requisition belongs to another department");
            }

            Vector deleteValues = new Vector();
            deleteValues.addElement(requisitionId);
            cvdal.setSQL("deleteBudgetRequisition", deleteValues);
            int affectedRows = cvdal.executeUpdate();
            if(affectedRows != 1){
                throw new IllegalStateException("Budget requisition was not deleted");
            }

            session.setAttribute("requisitionSaved", "Budget requisition deleted successfully.");
            return mapping.findForward(Success);
        }catch(Exception e){
            e.printStackTrace();
            String err = eh.getError("138620");
            HashMap hmErr = new HashMap();
            hmErr.put("no", "138620");
            hmErr.put("Source", "DeleteBudgetRequisitionHandler");
            hmErr.put("err", err);
            hmErr.put("nxtpg", "BudgetRequisitionList.do");
            request.setAttribute("err", hmErr);
            request.setAttribute("eDetail", e);
            return mapping.findForward(GLOBAL_FORWARD_failure);
        }
    }
}
