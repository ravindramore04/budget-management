<%@ page import="java.util.*" %>
<%@ include file="/jsp/adminpanel/header.jsp" %>
<%!
    private String escapeHtml(Object value){
        if(value == null){
            return "";
        }
        String text = String.valueOf(value);
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    HashMap data = (HashMap)request.getAttribute("data");
    HashMap pageInfo = (HashMap)request.getAttribute("page");
    int currentPage = 1;
    int totalPages = 0;
    int totalRows = 0;
    if(pageInfo != null){
        currentPage = Integer.parseInt((String)pageInfo.get("current_page"));
        totalPages = Integer.parseInt((String)pageInfo.get("total_page"));
        totalRows = Integer.parseInt((String)pageInfo.get("total_rows"));
    }
    String savedMessage = (String)request.getAttribute("requisitionSaved");
    boolean printMode = Boolean.TRUE.equals(request.getAttribute("printMode"));
    String totalAmount = (String)request.getAttribute("totalAmount");
    if(totalAmount == null){
        totalAmount = "0.00";
    }
%>
<style>
    .requisition-report { width: 100%; border-collapse: collapse; font-size: 13px; }
    .requisition-report th, .requisition-report td { border: 1px solid #9aa4aa; padding: 6px; }
    .requisition-report th { background: #d4dae2; text-align: left; }
    .requisition-total { font-weight: bold; background: #e6e9ec; }
    .requisition-actions { margin: 12px 0; }
    .requisition-actions a, .requisition-actions button, .requisition-actions input { margin-right: 8px; }
    .requisition-empty { text-align: center; padding: 18px; }
    .requisition-print-header { display: none; }
    @media print {
        @page { size: A4 portrait; margin: 8mm; }
        html, body {
            height: auto !important;
            min-height: 0 !important;
            overflow: visible !important;
        }
        #t1 {
            overflow: visible !important;
            height: auto !important;
            max-height: none !important;
        }
        #t1 table[height="100%"] {
            height: auto !important;
        }
        body > table[bgcolor="#E6F3FF"] {
            display: none !important;
        }
        .requisition-print-header {
            display: block;
            text-align: center;
            margin: 0 0 10px 0;
        }
        .requisition-print-header .college-name {
            font-size: 17px;
            font-weight: bold;
        }
        .requisition-print-header .college-address {
            font-size: 13px;
            font-weight: bold;
        }
        .requisition-actions, .requisition-pagination, .innertitle { display: none !important; }
        .requisition-report { font-size: 10px; }
        .requisition-report th, .requisition-report td { padding: 3px; }
        .requisition-report tr { page-break-inside: avoid; break-inside: avoid; }
    }
</style>
<script>
function requisitionNavigation(code){
    document.RequisitionList.NAV.value = code;
    document.RequisitionList.submit();
}
function deleteRequisition(requisitionId){
    if(confirm("Delete this pending requisition?")){
        window.location.href = "<%=strPath%>DeleteBudgetRequisition.do?id=" + encodeURIComponent(requisitionId);
    }
}
<% if(printMode){ %>
window.onload = function(){
    setTimeout(function(){ window.print(); }, 100);
};
<% } %>
</script>
<form name="RequisitionList" method="post" action="<%=strPath%>BudgetRequisitionList.do">
    <input type="hidden" name="NAV" value="">
    <input type="hidden" name="current_page" value="<%=currentPage%>">
    <td width="80%" valign="top" align="center">
        <% if(printMode){ %>
        <div class="requisition-print-header">
            <div class="college-name">MIT ARTS,COMMERCE &amp; SCIENCE COLLEGE</div>
            <div class="college-address">ALANDI(D), PUNE , Finance Year : 2027-2028</div>
        </div>
        <% } %>
        <table width="100%" border="0" cellspacing="1" cellpadding="1" align="center">
            <tr><td colspan="8" class="titles" align="left">Budget Requisition Report</td></tr>
            <% if(savedMessage != null){ %>
            <tr><td colspan="8" class="link"><%=escapeHtml(savedMessage)%></td></tr>
            <% } %>
            <tr><td colspan="8" class="link">
                <span>Total requisitions: <%=totalRows%></span>
                <div class="requisition-actions">
                    <a href="<%=strPath%>BudgetRequisitionList.do?export=csv">Download CSV</a>
                    <a href="<%=strPath%>BudgetRequisitionList.do?print=true" target="_blank">Print / Save PDF</a>
                    <a href="<%=strPath%>showBudgetRequisition.do?opr=1&amp;id=0">New Requisition</a>
                </div>
            </td></tr>
            <tr>
                <td colspan="8">
                    <table class="requisition-report">
                        <thead><tr>
                            <th>Sr. No.</th><th>Requisition Date</th><th>Budget Head</th>
                            <th>Requested Amount</th>
                            <th>Status</th><th>Remark</th><th>Department</th>
                            <% if(!printMode){ %><th>Action</th><% } %>
                        </tr></thead>
                        <tbody>
                        <%
                            if(data != null && !data.isEmpty()){
                                for(int index = 0; index < data.size(); index++){
                                    HashMap row = (HashMap)data.get(String.valueOf(index));
                                    if(row != null){
                        %>
                        <tr>
                            <td><%=((currentPage - 1) * 20) + index + 1%></td>
                            <td><%=escapeHtml(row.get("Dt"))%></td>
                            <td><%=escapeHtml(row.get("budget_head_name"))%></td>
                            <td align="right"><%=escapeHtml(row.get("dblRequestedAmount"))%></td>
                            <td><%=escapeHtml(row.get("strStatus"))%></td>
                            <td><%=escapeHtml(row.get("strRemark"))%></td>
                            <td><%=escapeHtml(row.get("department_name"))%></td>
                            <% if(!printMode){ %>
                            <td>
                                <% if("Pending".equals(String.valueOf(row.get("strStatus")))){ %>
                                <a href="<%=strPath%>showBudgetRequisition.do?opr=2&amp;id=<%=escapeHtml(row.get("RequisitionId"))%>">Edit</a>
                                &nbsp;<a href="#" onclick="deleteRequisition('<%=escapeHtml(row.get("RequisitionId"))%>'); return false;">Delete</a>
                                <% } %>
                            </td>
                            <% } %>
                        </tr>
                        <%
                                    }
                                }
                            }else{
                        %>
                        <tr><td colspan="8" class="requisition-empty">No requisitions found.</td></tr>
                        <% } %>
                        <tr class="requisition-total">
                            <td colspan="3">Total Amount</td>
                            <td align="right"><%=escapeHtml(totalAmount)%></td>
                            <td colspan="5"></td>
                        </tr>
                        </tbody>
                    </table>
                </td>
            </tr>
            <tr class="requisition-pagination"><td colspan="8" align="center">
                <% if(currentPage > 1){ %>
                    <input type="button" value="First" onclick="requisitionNavigation('1')">
                    <input type="button" value="Previous" onclick="requisitionNavigation('3')">
                <% } %>
                <span>Page <%=currentPage%> of <%=totalPages%></span>
                <% if(currentPage < totalPages){ %>
                    <input type="button" value="Next" onclick="requisitionNavigation('2')">
                    <input type="button" value="Last" onclick="requisitionNavigation('4')">
                <% } %>
            </td></tr>
        </table>
    </td>
</form>
<%@ include file="/jsp/include/footer.jsp" %>
