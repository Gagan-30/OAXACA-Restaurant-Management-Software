import {useEffect, useState} from 'react';
import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import AddItem from '../components/layout/AddItem';
import MenuList from '../components/menu/MenuList';
import {addMenuItem, getMenuItems} from '../services/menuService.ts';
import type {MenuItem} from '../types/MenuItem';
import './WaiterMenuPage.css';


const WaiterMenuPage = () => {
    const [items, setItems] = useState<MenuItem[]>([]);

    useEffect(() => {
        getMenuItems()
            .then(setItems)
            .catch(console.error);
    }, []);

    const addItemHandler = async (data: Omit<MenuItem, 'id'>) => {
        try {
            // Call backend to save item
            const savedItem = await addMenuItem(data);

            // Update local state with saved item (which now has an ID from the backend)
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