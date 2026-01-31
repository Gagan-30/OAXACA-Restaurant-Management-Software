import {useState} from 'react';

import SideNav from '../components/layout/SideNav';
import Header from '../components/layout/Header';
import AddItem from '../components/layout/AddItem';
import MenuList from '../components/menu/MenuList';
import type {MenuItem} from '../types/MenuItem';
import './WaiterMenuPage.css';

const initialMenuItems: MenuItem[] = [
    {id: '1', name: 'Food 1', price: 8.50, available: true, description: "Food Description 1"},
    {id: '2', name: 'Food 2', price: 9.00, available: true, description: "Food Description 2"},
    {id: '3', name: 'Food 3', price: 4.50, available: false, description: "Food Description 3"},];

const WaiterMenuPage = () => {

    const [items, setItems] = useState<MenuItem[]>(initialMenuItems);

    /* Add a new menu item to the state with a generated id. */
    const addItemHandler = (item: Omit<MenuItem, 'id'>) => {
        const id = Date.now().toString();
        /* Add the new item to the existing menu items */
        setItems((prev) => [...prev, {...item, id}]);
    };

    return (<div className="waiter-menu-page">
            <SideNav/>

            <main className="menu-main-content">
                <Header
                    title="Menu Management"
                    subtitle="Manage menu"
                />

                <AddItem onAdd={addItemHandler}/>

                <MenuList
                    items={items}
                    setItems={setItems}
                />
            </main>
        </div>);
};

export default WaiterMenuPage;