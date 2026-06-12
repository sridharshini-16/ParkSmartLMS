const maxSpots = {
    f1: { moto: 10, car: 15, truck: 5 },
    f2: { moto: 10, car: 15, truck: 5 },
    f3: { moto: 10, car: 15, truck: 5 }
};

let currentSpots = JSON.parse(JSON.stringify(maxSpots));
let isSimulating = false;
let simInterval = null;
let totalCapacity = 90;

// DOM Elements
const occupiedVal = document.getElementById('occupied-val');
const occupiedDesc = document.getElementById('occupied-desc');
const availableVal = document.getElementById('available-val');
const ticketsVal = document.getElementById('tickets-val');
const activityLog = document.getElementById('activity-log');
const btnSim = document.getElementById('btn-sim');
const simText = document.getElementById('sim-text');
const btnArrival = document.getElementById('btn-arrival');
const btnDeparture = document.getElementById('btn-departure');
const btnReset = document.getElementById('btn-reset');

function updateDashboard() {
    let available = 0;
    
    // Update individual floors
    for (let floor of ['f1', 'f2', 'f3']) {
        for (let type of ['moto', 'car', 'truck']) {
            let count = currentSpots[floor][type];
            let maxCount = maxSpots[floor][type];
            available += count;
            
            let el = document.getElementById(`${floor}-${type}`);
            if (el) {
                el.innerText = `${count}/${maxCount}`;
                if (count === 0) {
                    el.className = 'text-red';
                } else if (count <= maxCount * 0.3) {
                    el.className = 'text-blue'; // or orange if we had it, using blue as neutral
                } else {
                    el.className = 'text-green';
                }
            }
        }
    }
    
    let occupied = totalCapacity - available;
    let percent = Math.round((occupied / totalCapacity) * 100);
    
    occupiedVal.innerText = occupied;
    occupiedDesc.innerText = `${percent}% full`;
    availableVal.innerText = available;
    ticketsVal.innerText = occupied;
}

function addLog(message) {
    const now = new Date();
    const timeString = now.toTimeString().split(' ')[0].substring(0, 5); // HH:MM
    
    const entry = document.createElement('div');
    entry.className = 'log-entry';
    entry.innerHTML = `
        <span class="log-time">${timeString}</span>
        <span class="log-msg text-blue">${message}</span>
    `;
    
    activityLog.prepend(entry);
    
    // Keep only last 50 logs
    if (activityLog.children.length > 50) {
        activityLog.removeChild(activityLog.lastChild);
    }
}

function handleArrival() {
    // Find available spots
    let availableList = [];
    for (let floor of ['f1', 'f2', 'f3']) {
        for (let type of ['moto', 'car', 'truck']) {
            if (currentSpots[floor][type] > 0) {
                availableList.push({floor, type});
            }
        }
    }
    
    if (availableList.length === 0) {
        addLog('System full. Vehicle denied entry.');
        return false;
    }
    
    // Pick random available spot
    const idx = Math.floor(Math.random() * availableList.length);
    const {floor, type} = availableList[idx];
    
    currentSpots[floor][type]--;
    const vehicleName = type === 'moto' ? 'Motorcycle' : (type === 'car' ? 'Car' : 'Truck');
    const floorName = floor === 'f1' ? '1' : (floor === 'f2' ? '2' : '3');
    
    addLog(`Arrival: ${vehicleName} parked on Floor ${floorName}.`);
    updateDashboard();
    return true;
}

function handleDeparture() {
    // Find occupied spots
    let occupiedList = [];
    for (let floor of ['f1', 'f2', 'f3']) {
        for (let type of ['moto', 'car', 'truck']) {
            if (currentSpots[floor][type] < maxSpots[floor][type]) {
                occupiedList.push({floor, type});
            }
        }
    }
    
    if (occupiedList.length === 0) {
        // addLog('System empty. No vehicles to depart.'); // Too spammy for sim
        return false;
    }
    
    // Pick random occupied spot
    const idx = Math.floor(Math.random() * occupiedList.length);
    const {floor, type} = occupiedList[idx];
    
    currentSpots[floor][type]++;
    const vehicleName = type === 'moto' ? 'Motorcycle' : (type === 'car' ? 'Car' : 'Truck');
    const floorName = floor === 'f1' ? '1' : (floor === 'f2' ? '2' : '3');
    
    addLog(`Departure: ${vehicleName} left Floor ${floorName}.`);
    updateDashboard();
    return true;
}

function toggleSimulation() {
    if (isSimulating) {
        clearInterval(simInterval);
        isSimulating = false;
        simText.innerText = 'Start simulation';
        btnSim.querySelector('.btn-icon').setAttribute('data-lucide', 'play');
        lucide.createIcons();
        addLog('Simulation stopped.');
    } else {
        isSimulating = true;
        simText.innerText = 'Stop simulation';
        btnSim.querySelector('.btn-icon').setAttribute('data-lucide', 'square');
        lucide.createIcons();
        addLog('Simulation started.');
        
        simInterval = setInterval(() => {
            // Randomly choose arrival or departure, heavily weighted to arrival if mostly empty
            let available = 0;
            for (let f in currentSpots) {
                for (let t in currentSpots[f]) {
                    available += currentSpots[f][t];
                }
            }
            
            let percentFull = (totalCapacity - available) / totalCapacity;
            let arriveProb = 0.8 - (percentFull * 0.6); // more full = less chance to arrive
            
            if (Math.random() < arriveProb) {
                handleArrival();
            } else {
                handleDeparture();
            }
            
        }, 1500); // every 1.5 seconds
    }
}

function resetAll() {
    if (isSimulating) {
        toggleSimulation();
    }
    currentSpots = JSON.parse(JSON.stringify(maxSpots));
    activityLog.innerHTML = `
        <div class="log-entry">
            <span class="log-time">${new Date().toTimeString().split(' ')[0].substring(0, 5)}</span>
            <span class="log-msg text-blue">System initialized. Floors: 3. Total spots: 90.</span>
        </div>
    `;
    updateDashboard();
    addLog('System manually reset.');
}

// Event Listeners
btnSim.addEventListener('click', toggleSimulation);
btnArrival.addEventListener('click', handleArrival);
btnDeparture.addEventListener('click', handleDeparture);
btnReset.addEventListener('click', resetAll);

// Initialize
updateDashboard();
