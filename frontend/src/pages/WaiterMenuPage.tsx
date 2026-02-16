import {useEffect, useState} from 'react';
import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import AddItem from '../components/layout/AddItem';
import MenuList from '../components/menu/MenuList';
import {addMenuItem, getMenuItems} from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './WaiterMenuPage.css';

// Map frontend category names to backend enum strings
const categoryMap: Record<MenuItem['category'], string> = {
    'Appetizers': 'STARTER',
    'Main Course': 'MAIN_COURSE',
    'Side': 'SIDE',
    'Dessert': 'DESSERT',
    'Beverage': 'BEVERAGE'
};

const WaiterMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);

    useEffect(() => {
        getMenuItems()
            .then(setItems)
            .catch(console.error);
    }, []);

    const addItemHandler = async (data: Omit<MenuItem, 'id'>) => {
        try {
            const payload = {
                ...data,
                category: categoryMap[data.category], // map to backend enum
                allergiesList: data.allergens ?? []
            };

            const savedItem = await addMenuItem(payload);
            setItems(prev => [...prev, savedItem]);
        } catch (error) {
            console.error('Failed to add menu item:', error);
        }
    };

    return (<div className="waiter-menu-page">
        <SideNav/>

        <main className="menu-main-content">
            <Header title="Menu Management" subtitle="Manage menu"/>
            <AddItem onAdd={addItemHandler}/>
            <MenuList items={items} setItems={setItems} onAddToBasket={() => {}}/>
        </main>
    </div>);
};

export default WaiterMenuPage;