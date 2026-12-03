document.addEventListener('DOMContentLoaded', () => {
    const byId=id=>document.getElementById(id);
    let items=[];
    async function load(){
        try{
            const [response, summary]=await Promise.all([
                forgeops.api('/api/maintenance/work-orders?page=0&size=100'),
                forgeops.api('/api/maintenance/technician/dashboard')
            ]);
            items=response.content;
            byId('assignedCount').textContent=summary.assigned;
            byId('pendingCount').textContent=summary.pending;
            byId('progressCount').textContent=summary.inProgress;
            byId('reviewCount').textContent=summary.submitted;
            byId('completedCount').textContent=summary.completedWorkOrders;
            const completed=byId('recentCompleted'); completed.replaceChildren();
            if(!summary.recentCompleted.length){const empty=document.createElement('li');empty.className='quiet-note';empty.textContent='No completed work orders yet.';completed.append(empty);}
            summary.recentCompleted.forEach(item=>{const entry=document.createElement('li');const title=document.createElement('strong');title.textContent=`${item.workOrderId} · ${item.machineName}`;const detail=document.createElement('span');detail.textContent=item.workPerformed||item.description;const time=document.createElement('time');time.dateTime=item.completedAt;time.textContent=item.completedAt?new Date(item.completedAt).toLocaleString():'Completed';entry.append(title,detail,time);completed.append(entry);});
            const body=byId('technicianWorkOrders');body.replaceChildren();byId('technicianEmpty').classList.toggle('hidden',items.length>0);
            const selectable=items.filter(item=>item.status==='IN_PROGRESS');const select=byId('workOrderSelect');select.replaceChildren();
            selectable.forEach(item=>{const option=document.createElement('option');option.value=item.id;option.textContent=`${item.workOrderId} · ${item.machineName}`;select.append(option);});
            if(!selectable.length){const option=document.createElement('option');option.value='';option.textContent='No in-progress work';select.append(option);}
            items.forEach(item=>{
                const row=document.createElement('tr');const work=document.createElement('td');work.textContent=`${item.workOrderId} · ${item.type} · ${item.priority}`;
                const machine=document.createElement('td');machine.textContent=`${item.machineId} · ${item.machineName}`;
                const date=document.createElement('td');date.textContent=item.scheduledDate||'Not scheduled';
                const status=document.createElement('td');const badge=document.createElement('span');badge.className=`status ${item.status.toLowerCase().replaceAll('_','-')}`;badge.textContent=item.status.replaceAll('_',' ');status.append(badge);
                const actions=document.createElement('td');
                const machineDetails=document.createElement('button');machineDetails.type='button';machineDetails.className='button button-small button-outline';machineDetails.textContent='Machine details';machineDetails.addEventListener('click',async()=>{try{const machine=await forgeops.api(`/api/assets/${item.assetId}`);byId('machineDetailsTitle').textContent=machine.name;byId('detailMachineId').textContent=machine.machineId;byId('detailMachineModel').textContent=[machine.manufacturer,machine.modelNumber].filter(Boolean).join(' · ')||'Not recorded';byId('detailMachineDepartment').textContent=machine.department;byId('detailMachineLocation').textContent=machine.factoryLocation;byId('detailMachineStatus').textContent=machine.status.replaceAll('_',' ');byId('detailMachineMaintenance').textContent=machine.lastMaintenanceDate||'Not recorded';byId('detailMachineWarranty').textContent=machine.warrantyExpiryDate||'Not recorded';byId('machineDetailsDialog').showModal();}catch(error){forgeops.showMessage(byId('technicianMessage'),error.message);}});actions.append(machineDetails);
                if(item.status==='ASSIGNED'){const button=document.createElement('button');button.className='button button-small button-primary';button.textContent='Start work';button.addEventListener('click',async()=>{try{await forgeops.api(`/api/maintenance/work-orders/${item.id}/start`,{method:'POST'});await load();}catch(error){forgeops.showMessage(byId('technicianMessage'),error.message);}});actions.append(button);}
                if(item.status==='SUBMITTED_FOR_REVIEW')actions.textContent='With manager';
                const history=document.createElement('button');history.className='button button-small button-outline';history.textContent='History';history.addEventListener('click',async()=>{try{const entries=await forgeops.api(`/api/maintenance/work-orders/${item.id}/history`);window.alert(entries.map(x=>`${new Date(x.occurredAt).toLocaleString()} · ${x.actorName}: ${x.action}${x.note?` — ${x.note}`:''}`).join('\n')||'No history yet.');}catch(error){forgeops.showMessage(byId('technicianMessage'),error.message);}});actions.append(history);
                row.append(work,machine,date,status,actions);body.append(row);
            });
        }catch(error){forgeops.showMessage(byId('technicianMessage'),error.message);}
    }
    byId('submissionForm').addEventListener('submit',async event=>{
        event.preventDefault();const orderId=byId('workOrderSelect').value;if(!orderId)return forgeops.showMessage(byId('technicianMessage'),'Start an assigned work order before submitting your notes.');
        const body={workPerformed:byId('workPerformed').value.trim()};
        const parts=byId('sparePartsUsed').value.trim();if(parts)body.sparePartsUsed=parts;
        const hours=byId('labourHours').value;if(hours)body.labourHours=Number(hours);
        const cost=byId('maintenanceCost').value;if(cost)body.maintenanceCost=Number(cost);
        const notes=byId('technicianNotes').value.trim();if(notes)body.notes=notes;
        try{const result=await forgeops.api(`/api/maintenance/work-orders/${orderId}/submit`,{method:'POST',body:JSON.stringify(body)});event.currentTarget.reset();forgeops.showMessage(byId('technicianMessage'),`${result.workOrderId} submitted for manager review.`,true);await load();}
        catch(error){forgeops.showMessage(byId('technicianMessage'),error.message);}
    });
    byId('closeMachineDetails').addEventListener('click',()=>byId('machineDetailsDialog').close());
    load();
});
