document.addEventListener('DOMContentLoaded', () => {
    const byId = id => document.getElementById(id);
    const techs = [];
    function renderMix(containerId, entries, emptyMessage) {
        const container = byId(containerId);
        container.replaceChildren();
        const total = entries.reduce((sum, entry) => sum + Math.max(0, Number(entry.value) || 0), 0);
        if (!total) {
            const empty = document.createElement('p');
            empty.className = 'quiet-note';
            empty.textContent = emptyMessage;
            container.append(empty);
            return;
        }
        const maximum = Math.max(...entries.map(entry => Number(entry.value) || 0), 1);
        entries.forEach(entry => {
            const row = document.createElement('div'); row.className = 'mix-row';
            const label = document.createElement('span'); label.className = 'mix-label'; label.textContent = entry.label;
            const track = document.createElement('span'); track.className = 'mix-track'; track.setAttribute('aria-hidden', 'true');
            const fill = document.createElement('span'); fill.className = `mix-fill ${entry.tone || ''}`; fill.style.width = `${Math.round((Number(entry.value) || 0) / maximum * 100)}%`; track.append(fill);
            const count = document.createElement('span'); count.className = 'mix-count'; count.textContent = String(entry.value);
            row.setAttribute('aria-label', `${entry.label}: ${entry.value}`); row.append(label, track, count); container.append(row);
        });
    }
    async function loadSummary() {
        const [data, assets] = await Promise.all([
            forgeops.api('/api/maintenance/dashboard'), forgeops.api('/api/assets/summary')
        ]);
        byId('totalMachines').textContent = assets.totalMachines;
        byId('operationalMachines').textContent = assets.operationalMachines;
        byId('underMaintenanceMachines').textContent = assets.underMaintenanceMachines;
        byId('totalWorkOrders').textContent = data.totalWorkOrders;
        byId('openCount').textContent = data.open;
        byId('progressCount').textContent = data.inProgress;
        byId('reviewCount').textContent = data.awaitingReview;
        byId('completedTotal').textContent = data.completedWorkOrders;
        byId('completedCount').textContent = data.completedThisMonth;
        byId('upcomingCount').textContent = data.upcomingScheduledMaintenance;
        byId('assetMixTotal').textContent = assets.totalMachines;
        byId('workMixTotal').textContent = data.totalWorkOrders;
        renderMix('assetMixRows', [
            { label: 'Operational', value: assets.operationalMachines, tone: 'tone-green' },
            { label: 'Under maintenance', value: assets.underMaintenanceMachines, tone: 'tone-peach' },
            { label: 'Inactive', value: assets.inactiveMachines, tone: 'tone-muted' }
        ], 'No asset status data is available yet.');
        const statuses = [
            ['CREATED', 'Created', 'tone-muted'], ['ASSIGNED', 'Assigned', ''],
            ['IN_PROGRESS', 'In progress', 'tone-peach'], ['SUBMITTED_FOR_REVIEW', 'Awaiting review', 'tone-lilac'],
            ['COMPLETED', 'Completed', 'tone-green'], ['CANCELLED', 'Cancelled', 'tone-muted']
        ];
        renderMix('workMixRows', statuses.map(([key, label, tone]) => ({ label, value: data.byStatus?.[key] ?? 0, tone })), 'No work orders are recorded yet.');
        const activityList = byId('recentActivities');
        activityList.replaceChildren();
        if (!data.recentActivities.length) {
            const empty = document.createElement('li'); empty.className = 'quiet-note'; empty.textContent = 'No maintenance activity recorded yet.'; activityList.append(empty);
        } else {
            data.recentActivities.forEach(activity => {
                const item = document.createElement('li');
                const heading = document.createElement('strong'); heading.textContent = `${activity.action} · ${activity.actorName}`;
                const detail = document.createElement('span'); detail.textContent = activity.note || `Work order ${activity.workOrderId}`;
                const time = document.createElement('time'); time.dateTime = activity.occurredAt; time.textContent = new Date(activity.occurredAt).toLocaleString();
                item.append(heading, detail, time); activityList.append(item);
            });
        }
    }
    async function loadOptions() {
        const [machines, availableTechs] = await Promise.all([
            forgeops.api('/api/maintenance/machines'), forgeops.api('/api/maintenance/technicians')
        ]);
        techs.splice(0, techs.length, ...availableTechs);
        const select = byId('machine'); select.replaceChildren();
        machines.forEach(item => { const option=document.createElement('option'); option.value=item.id; option.textContent=`${item.machineId} · ${item.name} · ${item.department}`; select.append(option); });
        if (!machines.length) { const option=document.createElement('option'); option.value=''; option.textContent='No machines received yet'; select.append(option); }
    }
    async function loadAssetDirectory() {
        try {
            const params = new URLSearchParams({ page: '0', size: '100' });
            if (byId('machineSearch').value.trim()) params.set('query', byId('machineSearch').value.trim());
            if (byId('machineStatusFilter').value) params.set('status', byId('machineStatusFilter').value);
            const result = await forgeops.api(`/api/assets?${params}`);
            const body = byId('assetRows'); body.replaceChildren();
            byId('assetsEmpty').classList.toggle('hidden', result.content.length > 0);
            result.content.forEach(machine => {
                const row = document.createElement('tr');
                const identity = document.createElement('td'); identity.textContent = `${machine.machineId} · ${machine.name}`;
                const department = document.createElement('td'); department.textContent = machine.department;
                const statusCell = document.createElement('td');
                const status = document.createElement('span'); status.className = `status ${machine.status.toLowerCase().replaceAll('_', '-')}`; status.textContent = machine.status.replaceAll('_', ' '); statusCell.append(status);
                const actions = document.createElement('td'); const area = document.createElement('div'); area.className = 'row-actions';
                area.append(actionButton('Edit','button-outline',()=>beginAssetEdit(machine)));
                const nextStatus = document.createElement('select'); nextStatus.setAttribute('aria-label',`Set status for ${machine.machineId}`);
                ['OPERATIONAL','UNDER_MAINTENANCE','INACTIVE'].forEach(value=>{const option=document.createElement('option');option.value=value;option.textContent=value.replaceAll('_',' ');option.selected=value===machine.status;nextStatus.append(option);});
                area.append(nextStatus,actionButton('Apply status','button-primary',async()=>{
                    try{await forgeops.api(`/api/assets/${machine.id}/status`,{method:'PATCH',body:JSON.stringify({status:nextStatus.value})});await refresh();}
                    catch(error){forgeops.showMessage(byId('assetsMessage'),error.message);}
                }));
                actions.append(area); row.append(identity,department,statusCell,actions); body.append(row);
            });
        } catch(error) { forgeops.showMessage(byId('assetsMessage'),error.message); }
    }
    function beginAssetEdit(machine) {
        const form = byId('assetForm');
        ['id','name','manufacturer','modelNumber','serialNumber','department','factoryLocation','purchaseDate','installationDate','warrantyExpiryDate','description']
            .forEach(key=>{form.elements.namedItem(key).value=machine[key]||'';});
        byId('assetFormTitle').textContent = `Edit ${machine.machineId}`;
        byId('assetSubmitButton').textContent = 'Save machine changes';
        byId('cancelAssetEdit').classList.remove('hidden');
        form.scrollIntoView({behavior:'smooth',block:'center'});
    }
    function resetAssetForm() {
        byId('assetForm').reset();
        byId('assetFormTitle').textContent = 'Register a machine';
        byId('assetSubmitButton').textContent = 'Register machine';
        byId('cancelAssetEdit').classList.add('hidden');
    }
    function actionButton(label, className, callback) {
        const button=document.createElement('button'); button.type='button'; button.className=`button button-small ${className}`; button.textContent=label; button.addEventListener('click', callback); return button;
    }
    function openWorkOrderEditor(item) {
        byId('editWorkOrderId').value = item.id;
        byId('editType').value = item.type;
        byId('editPriority').value = item.priority;
        byId('editScheduledDate').value = item.scheduledDate || '';
        byId('editDescription').value = item.description;
        byId('editWorkOrderMessage').textContent = '';
        byId('editWorkOrderDialog').showModal();
    }
    async function loadWorkOrders() {
        try {
            const params=new URLSearchParams({ page:'0', size:'100' });
            if (byId('statusFilter').value) params.set('status', byId('statusFilter').value);
            if (byId('workSearch').value.trim()) params.set('query', byId('workSearch').value.trim());
            const result=await forgeops.api(`/api/maintenance/work-orders?${params}`);
            const body=byId('workOrdersTable'); body.replaceChildren();
            byId('workOrdersEmpty').classList.toggle('hidden', result.content.length>0);
            result.content.forEach(item => {
                const row=document.createElement('tr');
                const work=document.createElement('td'); work.textContent=`${item.workOrderId} · ${item.type} · ${item.priority}`;
                const machine=document.createElement('td'); machine.textContent=`${item.machineId} · ${item.machineName}`;
                const technician=document.createElement('td'); technician.textContent=item.technicianName || 'Unassigned';
                const status=document.createElement('td'); const badge=document.createElement('span'); badge.className=`status ${item.status.toLowerCase().replaceAll('_','-')}`; badge.textContent=item.status.replaceAll('_',' '); status.append(badge);
                const actions=document.createElement('td'); const area=document.createElement('div'); area.className='row-actions';
                if (item.status==='CREATED') {
                    area.append(actionButton('Edit','button-outline',()=>openWorkOrderEditor(item)));
                    const select=document.createElement('select'); select.setAttribute('aria-label',`Assign ${item.workOrderId}`);
                    techs.forEach(tech=>{const option=document.createElement('option');option.value=tech.id;option.textContent=tech.displayName;select.append(option);});
                    if (!techs.length) { const option=document.createElement('option');option.value='';option.textContent='No active technicians';select.append(option); }
                    const assignButton=actionButton('Assign','button-outline',async()=>{
                        try { await forgeops.api(`/api/maintenance/work-orders/${item.id}/assign`,{method:'POST',body:JSON.stringify({technicianId:select.value})}); await refresh(); }
                        catch(error){forgeops.showMessage(byId('workOrdersMessage'),error.message);}
                    });
                    if (!techs.length) assignButton.disabled=true;
                    area.append(select,assignButton,actionButton('Cancel','button-outline',async()=>{try{await forgeops.api(`/api/maintenance/work-orders/${item.id}/cancel`,{method:'POST'});await refresh();}catch(error){forgeops.showMessage(byId('workOrdersMessage'),error.message);}}));
                } else if (item.status==='ASSIGNED') {
                    area.append(actionButton('Edit','button-outline',()=>openWorkOrderEditor(item)));
                } else if (item.status==='SUBMITTED_FOR_REVIEW') {
                    area.append(actionButton('Approve','button-primary',async()=>{try{await forgeops.api(`/api/maintenance/work-orders/${item.id}/approve`,{method:'POST',body:JSON.stringify({notes:''})});await refresh();}catch(error){forgeops.showMessage(byId('workOrdersMessage'),error.message);}}));
                    area.append(actionButton('Return for rework','button-peach',async()=>{const explanation=window.prompt('Explain what the technician needs to complete:');if(!explanation)return;try{await forgeops.api(`/api/maintenance/work-orders/${item.id}/return`,{method:'POST',body:JSON.stringify({explanation})});await refresh();}catch(error){forgeops.showMessage(byId('workOrdersMessage'),error.message);}}));
                }
                area.append(actionButton('History','button-outline',async()=>{try{const events=await forgeops.api(`/api/maintenance/work-orders/${item.id}/history`);window.alert(events.map(x=>`${new Date(x.occurredAt).toLocaleString()} · ${x.actorName}: ${x.action}${x.note?` — ${x.note}`:''}`).join('\n')||'No history yet.');}catch(error){forgeops.showMessage(byId('workOrdersMessage'),error.message);}}));
                actions.append(area); row.append(work,machine,technician,status,actions); body.append(row);
            });
        } catch(error) { forgeops.showMessage(byId('workOrdersMessage'),error.message); }
    }
    async function refresh() {
        try { await Promise.all([loadSummary(),loadOptions(),loadAssetDirectory(),loadWorkOrders()]); }
        catch(error) { forgeops.showMessage(byId('workOrdersMessage'),error.message); }
    }
    byId('assetForm').addEventListener('submit',async event=>{
        event.preventDefault(); const data=Object.fromEntries(new FormData(event.currentTarget));
        const assetId=data.id; delete data.id;
        for (const key of ['purchaseDate','installationDate','warrantyExpiryDate']) if (!data[key]) delete data[key];
        if (!data.serialNumber) delete data.serialNumber; if (!data.manufacturer) delete data.manufacturer;
        try {
            const asset=assetId
                ? await forgeops.api(`/api/assets/${assetId}`,{method:'PUT',body:JSON.stringify(data)})
                : await forgeops.api('/api/assets',{method:'POST',body:JSON.stringify(data)});
            resetAssetForm(); forgeops.showMessage(byId('assetMessage'),assetId?`${asset.machineId} updated.`:`${asset.machineId} registered. Refresh after the event reaches Maintenance Service.`,true); await refresh();
        }
        catch(error){forgeops.showMessage(byId('assetMessage'),error.message);}
    });
    byId('cancelAssetEdit').addEventListener('click',resetAssetForm);
    byId('machineSearch').addEventListener('keydown',event=>{if(event.key==='Enter'){event.preventDefault();loadAssetDirectory();}});
    byId('machineStatusFilter').addEventListener('change',loadAssetDirectory);
    byId('refreshMachines').addEventListener('click',loadAssetDirectory);
    byId('editWorkOrderForm').addEventListener('submit',async event=>{
        event.preventDefault();
        const body={type:byId('editType').value,priority:byId('editPriority').value,
            description:byId('editDescription').value.trim(),scheduledDate:byId('editScheduledDate').value||null};
        try{
            await forgeops.api(`/api/maintenance/work-orders/${byId('editWorkOrderId').value}`,{method:'PUT',body:JSON.stringify(body)});
            byId('editWorkOrderDialog').close();
            forgeops.showMessage(byId('workOrdersMessage'),'Work order updated.',true);
            await refresh();
        }catch(error){forgeops.showMessage(byId('editWorkOrderMessage'),error.message);}
    });
    byId('cancelWorkOrderEdit').addEventListener('click',()=>byId('editWorkOrderDialog').close());
    byId('workOrderForm').addEventListener('submit',async event=>{
        event.preventDefault();
        const data={assetId:byId('machine').value,type:byId('type').value,priority:byId('priority').value,description:byId('description').value.trim()};
        if(byId('scheduledDate').value)data.scheduledDate=byId('scheduledDate').value;
        try{const item=await forgeops.api('/api/maintenance/work-orders',{method:'POST',body:JSON.stringify(data)});event.currentTarget.reset();forgeops.showMessage(byId('workOrderMessage'),`${item.workOrderId} created.`,true);await refresh();}
        catch(error){forgeops.showMessage(byId('workOrderMessage'),error.message);}
    });
    byId('refreshWorkOrders').addEventListener('click',refresh);
    byId('statusFilter').addEventListener('change',loadWorkOrders);
    byId('workSearch').addEventListener('keydown',event=>{if(event.key==='Enter'){event.preventDefault();loadWorkOrders();}});
    refresh();
});
